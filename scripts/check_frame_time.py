#!/usr/bin/env python3
"""Fail the CI frame-time gate when measured P95 exceeds the existing
30ms regression threshold (FrameTimeMonitor.Stats.REGRESSION_THRESHOLD_MS).

Reads Macrobenchmark JSON results produced by
`:benchmark:connectedBenchmarkAndroidTest`. Uses only the Python standard
library.
"""

from __future__ import annotations

import json
import pathlib
import sys

RESULTS_DIR = pathlib.Path("benchmark/build/outputs/connected_android_test_additional_output")
P95_LIMIT_MS = 30.0
FRAME_METRIC = "frameDurationCpuMs"
# Cold/warm startup includes splash and first-layout frames; the 30ms gate is
# for steady-state frames, so only the dedicated homeFrameTime test is gated.
GATED_TEST = "homeFrameTime"


def iter_p95(data: object):
    if isinstance(data, dict):
        if "benchmarks" in data:
            for benchmark in data["benchmarks"]:
                name = benchmark.get("name", "") if isinstance(benchmark, dict) else ""
                if GATED_TEST in name:
                    yield from iter_p95(benchmark)
        sampled = data.get("sampledMetrics")
        if isinstance(sampled, dict):
            metric = sampled.get(FRAME_METRIC)
            if isinstance(metric, dict) and isinstance(metric.get("P95"), (int, float)):
                yield float(metric["P95"])
        # Also accept a bare metric map for forward compatibility.
        for key, value in data.items():
            if key != FRAME_METRIC or not isinstance(value, dict):
                continue
            if isinstance(value.get("P95"), (int, float)):
                yield float(value["P95"])
    elif isinstance(data, list):
        for item in data:
            yield from iter_p95(item)


def main() -> int:
    if not RESULTS_DIR.exists():
        print(f"FAIL: no Macrobenchmark results at {RESULTS_DIR}")
        return 1
    values = []
    for path in sorted(RESULTS_DIR.rglob("*.json")):
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError) as error:
            print(f"FAIL: cannot read {path}: {error}")
            return 1
        values.extend(iter_p95(data))
    if not values:
        print(f"FAIL: no {FRAME_METRIC} P95 measurements found under {RESULTS_DIR}")
        return 1
    print(f"Measured {FRAME_METRIC} P95 values (ms): {values}")
    worst = max(values)
    if worst > P95_LIMIT_MS:
        print(f"FAIL: P95 {worst}ms exceeds {P95_LIMIT_MS}ms regression threshold")
        return 1
    print(f"PASS: worst P95 {worst}ms <= {P95_LIMIT_MS}ms")
    return 0


if __name__ == "__main__":
    sys.exit(main())
