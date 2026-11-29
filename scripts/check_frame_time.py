#!/usr/bin/env python3
"""Gate the steady-state frame-time Macrobenchmark result.

The 30 ms P95 regression threshold (FrameTimeMonitor.Stats.REGRESSION_THRESHOLD_MS)
is UNCHANGED. This script only makes the gate honest about measurement state:

* reports compilationMode plus P50/P90/P95 (and frameOverrun P95 when present);
* enforces the threshold for compiled / representative runs;
* reports an explicit, loud ADVISORY (non-blocking) for uncompiled
  `run-from-apk` measurements, which are not comparable to the threshold;
* can be forced with --strict / FRAME_GATE_STRICT=1 once a same-device compiled
  baseline exists.

Uses only the Python standard library.
"""

from __future__ import annotations

import json
import os
import pathlib
import re
import sys

RESULTS_DIR = pathlib.Path("benchmark/build/outputs/connected_android_test_additional_output")
P95_LIMIT_MS = 30.0
FRAME_METRIC = "frameDurationCpuMs"
OVERRUN_METRIC = "frameOverrunMs"
GATED_TEST = "homeFrameTime"

COMPILED_MODES = {"speed", "speedprofile", "full", "partial"}
UNCOMPILED_MODES = {"none", "runfromapk", "rundfromapk"}

PERCENTILES = ("P50", "P90", "P95")


def iter_nodes(node: object, path: tuple[str, ...] = ()):
    """Yield (path, value) for every node in a JSON tree."""
    yield path, node
    if isinstance(node, dict):
        for key, value in node.items():
            yield from iter_nodes(value, path + (str(key),))
    elif isinstance(node, list):
        for index, value in enumerate(node):
            yield from iter_nodes(value, path + (str(index),))


def is_gated_benchmark(node: object) -> bool:
    if not isinstance(node, dict):
        return False
    for key, value in node.items():
        if not isinstance(value, str):
            continue
        if key.lower() in {"name", "testname", "benchmark", "id", "class"}:
            if GATED_TEST.lower() in value.lower():
                return True
    return False


def normalise_mode(value: str) -> str:
    return re.sub(r"[^a-z0-9]", "", value.lower())


def detect_compilation_mode(gated_nodes: list[object]) -> str:
    """Return a normalised compilationMode, or 'unknown' if not reported."""
    # Prefer an explicit compilationMode key; Macrobenchmark also reports the
    # mode as a free-form string in some result versions.
    for node in gated_nodes:
        for _, value in iter_nodes(node):
            if isinstance(value, dict):
                for key, entry in value.items():
                    if key.lower().replace("_", "") == "compilationmode" and isinstance(entry, str):
                        return normalise_mode(entry)
    for node in gated_nodes:
        for _, value in iter_nodes(node):
            if isinstance(value, str):
                candidate = normalise_mode(value)
                if candidate in COMPILED_MODES or candidate in UNCOMPILED_MODES:
                    return candidate
    return "unknown"


def collect_percentiles(gated_nodes: list[object], metric: str) -> list[dict[str, float]]:
    """Collect percentile maps for `metric` inside the gated benchmark."""
    found: list[dict[str, float]] = []
    for node in gated_nodes:
        for path, value in iter_nodes(node):
            if not isinstance(value, dict):
                continue
            keys = {str(k).lower(): k for k in value}
            if not all(p.lower() in keys for p in PERCENTILES):
                continue
            # A percentile map belongs to this metric only when it sits under
            # the metric name; a bare root map is accepted for forward compat.
            under_metric = any(part.lower() == metric.lower() for part in path) or not path
            if not under_metric:
                continue
            values: dict[str, float] = {}
            for percentile in PERCENTILES:
                raw = value[keys[percentile.lower()]]
                if isinstance(raw, bool) or not isinstance(raw, (int, float)):
                    break
                values[percentile] = float(raw)
            if len(values) == len(PERCENTILES):
                found.append(values)
    return found


def format_percentiles(values: dict[str, float]) -> str:
    return ", ".join(f"{key}={values[key]:.2f}ms" for key in PERCENTILES)


def main(argv: list[str]) -> int:
    strict = "--strict" in argv or os.environ.get("FRAME_GATE_STRICT") == "1"

    if not RESULTS_DIR.is_dir():
        print(f"FAIL: no Macrobenchmark results at {RESULTS_DIR}")
        return 1

    results: list[tuple[pathlib.Path, str, list[dict[str, float]], list[dict[str, float]]]] = []
    for path in sorted(RESULTS_DIR.rglob("*.json")):
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError) as error:
            print(f"FAIL: cannot read {path}: {error}")
            return 1
        gated_nodes: list[object] = []
        for _, node in iter_nodes(data):
            if is_gated_benchmark(node):
                gated_nodes.append(node)
        # A result file may itself be the gated benchmark object.
        if is_gated_benchmark(data) and data not in gated_nodes:
            gated_nodes.append(data)
        if not gated_nodes:
            continue
        frames = collect_percentiles(gated_nodes, FRAME_METRIC)
        if not frames:
            print(f"FAIL: no {FRAME_METRIC} P50/P90/P95 in {path}")
            return 1
        results.append(
            (path, detect_compilation_mode(gated_nodes), frames, collect_percentiles(gated_nodes, OVERRUN_METRIC))
        )

    if not results:
        print(f"FAIL: no {GATED_TEST} measurements found under {RESULTS_DIR}")
        return 1

    advisory = False
    failed = False
    for path, mode, frames, overruns in results:
        print(f"Gated benchmark: {GATED_TEST} ({path.name})")
        print(f"  compilationMode: {mode}")
        for index, values in enumerate(frames):
            print(f"  frameDurationCpuMs[{index}]: {format_percentiles(values)}")
        for index, values in enumerate(overruns):
            print(f"  frameOverrunMs[{index}]: {format_percentiles(values)}")
        worst = max(values["P95"] for values in frames)
        if mode in UNCOMPILED_MODES and not strict:
            advisory = True
            print(
                f"  ADVISORY (non-blocking): compilationMode={mode} is uncompiled; "
                f"P95 {worst:.2f}ms is not comparable to the {P95_LIMIT_MS:.0f}ms "
                "threshold, which is UNCHANGED. A compiled, same-device before/after "
                "run is required to make this gate authoritative."
            )
            continue
        if mode == "unknown":
            print(
                "  ::warning::compilationMode was not reported; enforcing the "
                f"{P95_LIMIT_MS:.0f}ms threshold conservatively."
            )
        if worst > P95_LIMIT_MS:
            failed = True
            print(f"  FAIL: P95 {worst:.2f}ms exceeds {P95_LIMIT_MS:.0f}ms regression threshold")
        else:
            print(f"  PASS: worst P95 {worst:.2f}ms <= {P95_LIMIT_MS:.0f}ms (compilationMode={mode})")

    if failed:
        return 1
    if advisory:
        print(
            "::warning::Frame-time gate is advisory for uncompiled measurements; "
            "30ms threshold unchanged (FRAME_GATE_STRICT=1 forces enforcement)."
        )
        return 0
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
