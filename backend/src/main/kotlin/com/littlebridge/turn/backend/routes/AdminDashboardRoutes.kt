package com.littlebridge.turn.backend.routes

import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.adminDashboardRoutes() {
    route("/admin/dashboard") {
        get {
            call.respondText(
                htmlContent,
                ContentType.Text.Html,
                HttpStatusCode.OK,
            )
        }
    }
}

private val htmlContent = """
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Turn Admin Dashboard</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; background: #0f1117; color: #e1e4e8; }
        .login { max-width: 400px; margin: 100px auto; padding: 40px; background: #1a1d24; border-radius: 12px; }
        .login h1 { text-align: center; margin-bottom: 30px; color: #58a6ff; }
        .login input { width: 100%; padding: 12px; margin: 8px 0; background: #0f1117; border: 1px solid #30363d; border-radius: 6px; color: #e1e4e8; font-size: 14px; }
        .login button { width: 100%; padding: 12px; background: #238636; border: none; border-radius: 6px; color: white; font-size: 14px; cursor: pointer; margin-top: 16px; }
        .login button:hover { background: #2ea043; }
        .dashboard { display: none; }
        .nav { background: #161b22; padding: 16px 24px; display: flex; gap: 24px; align-items: center; border-bottom: 1px solid #30363d; }
        .nav h1 { color: #58a6ff; font-size: 18px; }
        .nav a { color: #8b949e; text-decoration: none; cursor: pointer; font-size: 14px; }
        .nav a:hover { color: #58a6ff; }
        .nav .spacer { flex: 1; }
        .content { padding: 24px; max-width: 1200px; margin: 0 auto; }
        .tab { display: none; }
        .tab.active { display: block; }
        .card { background: #161b22; border: 1px solid #30363d; border-radius: 8px; padding: 20px; margin-bottom: 16px; }
        .card h2 { font-size: 16px; margin-bottom: 16px; color: #58a6ff; }
        table { width: 100%; border-collapse: collapse; }
        th, td { text-align: left; padding: 10px 12px; border-bottom: 1px solid #21262d; font-size: 13px; }
        th { color: #8b949e; font-weight: 600; }
        .toggle { position: relative; width: 44px; height: 24px; background: #30363d; border-radius: 12px; cursor: pointer; transition: background 0.2s; }
        .toggle.on { background: #238636; }
        .toggle::after { content: ''; position: absolute; top: 2px; left: 2px; width: 20px; height: 20px; background: white; border-radius: 50%; transition: transform 0.2s; }
        .toggle.on::after { transform: translateX(20px); }
        .btn { padding: 8px 16px; background: #21262d; border: 1px solid #30363d; border-radius: 6px; color: #e1e4e8; cursor: pointer; font-size: 13px; }
        .btn:hover { background: #30363d; }
        .btn-danger { background: #da3633; border-color: #da3633; }
        .btn-danger:hover { background: #f85149; }
        .form-row { display: flex; gap: 12px; margin-bottom: 12px; flex-wrap: wrap; }
        .form-row input, .form-row select { flex: 1; min-width: 150px; padding: 8px 12px; background: #0f1117; border: 1px solid #30363d; border-radius: 6px; color: #e1e4e8; font-size: 13px; }
        .form-row label { min-width: 120px; padding-top: 10px; color: #8b949e; font-size: 13px; }
        .badge { padding: 2px 8px; border-radius: 12px; font-size: 11px; font-weight: 600; }
        .badge-green { background: #1b4332; color: #40d394; }
        .badge-red { background: #4a1e1e; color: #f85149; }
        .badge-yellow { background: #4a3e1e; color: #d29922; }
        .error { color: #f85149; font-size: 13px; margin-top: 8px; }
        .success { color: #40d394; font-size: 13px; margin-top: 8px; }
        #msg { position: fixed; top: 20px; right: 20px; padding: 12px 20px; border-radius: 8px; font-size: 14px; z-index: 9999; display: none; }
        #msg.show { display: block; }
        #msg.success { background: #1b4332; color: #40d394; }
        #msg.error { background: #4a1e1e; color: #f85149; }
        textarea { width: 100%; min-height: 200px; padding: 12px; background: #0f1117; border: 1px solid #30363d; border-radius: 6px; color: #e1e4e8; font-family: monospace; font-size: 12px; resize: vertical; }
    </style>
</head>
<body>
    <div id="msg"></div>

    <!-- Login -->
    <div class="login" id="loginPage">
        <h1>Turn Admin</h1>
        <input type="text" id="username" placeholder="Username" autocomplete="username">
        <input type="password" id="password" placeholder="Password" autocomplete="current-password">
        <button onclick="login()">Login</button>
        <div class="error" id="loginError"></div>
    </div>

    <!-- Dashboard -->
    <div class="dashboard" id="dashboard">
        <nav class="nav">
            <h1>Turn Admin</h1>
            <a onclick="showTab('levels')">Levels</a>
            <a onclick="showTab('characters')">Characters</a>
            <a onclick="showTab('worlds')">Worlds</a>
            <a onclick="showTab('ads')">Ads</a>
            <a onclick="showTab('premium')">Premium</a>
            <a onclick="showTab('assets')">Assets</a>
            <div class="spacer"></div>
            <a id="adminUser"></a>
            <a onclick="logout()">Logout</a>
        </nav>

        <div class="content">
            <!-- Levels Tab -->
            <div class="tab" id="tab-levels">
                <div class="card">
                    <h2>Add / Update Campaign Level</h2>
                    <div class="form-row"><label>ID</label><input type="text" id="lvlId" placeholder="level_101"></div>
                    <div class="form-row"><label>World</label><input type="number" id="lvlWorld" value="11"></div>
                    <div class="form-row"><label>Level #</label><input type="number" id="lvlNum" value="101"></div>
                    <div class="form-row"><label>Name</label><input type="text" id="lvlName" placeholder="Level Name"></div>
                    <div class="form-row"><label>Optimal Moves</label><input type="number" id="lvlOptimal" placeholder="optional"></div>
                    <div class="form-row"><label>Level JSON</label><textarea id="lvlJson" placeholder='{"id":"...","version":1,...}'></textarea></div>
                    <div class="form-row"><button class="btn" onclick="addLevel()">Save Level</button> <button class="btn" onclick="validateLevel()">Validate JSON</button></div>
                    <div id="lvlValidateResult"></div>
                </div>
                <div class="card">
                    <h2>Existing Levels</h2>
                    <table><thead><tr><th>ID</th><th>World</th><th>#</th><th>Name</th><th>Active</th><th>Actions</th></tr></thead><tbody id="levelsTable"></tbody></table>
                </div>
            </div>

            <!-- Characters Tab -->
            <div class="tab" id="tab-characters">
                <div class="card">
                    <h2>Add / Update Character</h2>
                    <div class="form-row"><label>ID</label><input type="text" id="charId" placeholder="ninja"></div>
                    <div class="form-row"><label>Name</label><input type="text" id="charName" placeholder="ninja"></div>
                    <div class="form-row"><label>Display Name</label><input type="text" id="charDisplayName" placeholder="Ninja"></div>
                    <div class="form-row"><label>Sprite URL</label><input type="text" id="charSprite" placeholder="/api/assets/ninja.png"></div>
                    <div class="form-row"><label>Unlock Type</label><select id="charUnlock"><option value="free">Free</option><option value="rewarded_ad">Rewarded Ad</option><option value="premium">Premium</option></select></div>
                    <div class="form-row"><label>Cost</label><input type="number" id="charCost" value="0"></div>
                    <div class="form-row"><label>Sort Order</label><input type="number" id="charSort" value="0"></div>
                    <div class="form-row"><button class="btn" onclick="addCharacter()">Save Character</button></div>
                </div>
                <div class="card">
                    <h2>Existing Characters</h2>
                    <table><thead><tr><th>ID</th><th>Name</th><th>Unlock</th><th>Cost</th><th>Active</th><th>Actions</th></tr></thead><tbody id="charactersTable"></tbody></table>
                </div>
            </div>

            <!-- Worlds Tab -->
            <div class="tab" id="tab-worlds">
                <div class="card">
                    <h2>Add / Update World</h2>
                    <div class="form-row"><label>World #</label><input type="number" id="worldNum" value="11"></div>
                    <div class="form-row"><label>Theme Name</label><input type="text" id="worldTheme" placeholder="Cosmic"></div>
                    <div class="form-row"><label>Banner URL</label><input type="text" id="worldBanner" placeholder="/api/assets/banner11.png"></div>
                    <div class="form-row"><label>Background URL</label><input type="text" id="worldBg" placeholder="/api/assets/bg11.png"></div>
                    <div class="form-row"><label>Level Start</label><input type="number" id="worldStart" value="101"></div>
                    <div class="form-row"><label>Level End</label><input type="number" id="worldEnd" value="110"></div>
                    <div class="form-row"><label>Coming Soon</label><select id="worldComingSoon"><option value="false">No</option><option value="true">Yes</option></select></div>
                    <div class="form-row"><label>Sort Order</label><input type="number" id="worldSort" value="11"></div>
                    <div class="form-row"><button class="btn" onclick="addWorld()">Save World</button></div>
                </div>
                <div class="card">
                    <h2>Existing Worlds</h2>
                    <table><thead><tr><th>#</th><th>Theme</th><th>Levels</th><th>Banner</th><th>Coming Soon</th><th>Actions</th></tr></thead><tbody id="worldsTable"></tbody></table>
                </div>
            </div>

            <!-- Ads Tab -->
            <div class="tab" id="tab-ads">
                <div class="card">
                    <h2>Ad Placement Control</h2>
                    <p style="color:#8b949e;margin-bottom:16px;font-size:13px;">Toggle individual ad placements on/off. Changes take effect immediately for all apps.</p>
                    <table><thead><tr><th>Placement</th><th>Enabled</th><th>Cooldown (s)</th></tr></thead><tbody id="adsTable"></tbody></table>
                </div>
            </div>

            <!-- Premium Tab -->
            <div class="tab" id="tab-premium">
                <div class="card">
                    <h2>Premium Feature Control</h2>
                    <p style="color:#8b949e;margin-bottom:16px;font-size:13px;">Toggle premium features and update product IDs / pricing.</p>
                    <table><thead><tr><th>Key</th><th>Value</th><th>Actions</th></tr></thead><tbody id="premiumTable"></tbody></table>
                </div>
            </div>

            <!-- Assets Tab -->
            <div class="tab" id="tab-assets">
                <div class="card">
                    <h2>Upload Asset</h2>
                    <p style="color:#8b949e;margin-bottom:16px;font-size:13px;">Upload images for world banners, backgrounds, and character sprites.</p>
                    <input type="file" id="assetFile" accept="image/*" style="margin-bottom:12px;color:#e1e4e8;">
                    <button class="btn" onclick="uploadAsset()">Upload</button>
                    <div id="assetResult" style="margin-top:12px;"></div>
                </div>
            </div>
        </div>
    </div>

    <script>
        const API = '/api';
        let token = localStorage.getItem('adminToken');
        let currentUser = localStorage.getItem('adminUser');

        function showMsg(text, type) {
            const msg = document.getElementById('msg');
            msg.textContent = text;
            msg.className = 'show ' + type;
            setTimeout(() => msg.className = '', 3000);
        }

        async function api(path, method, body) {
            const opts = { method: method || 'GET', headers: { 'Authorization': 'Bearer ' + token, 'Content-Type': 'application/json' } };
            if (body) opts.body = JSON.stringify(body);
            const res = await fetch(API + path, opts);
            if (res.status === 401) { logout(); throw new Error('Unauthorized'); }
            return res;
        }

        async function login() {
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;
            try {
                const res = await fetch(API + '/admin/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, password })
                });
                if (!res.ok) { document.getElementById('loginError').textContent = 'Invalid credentials'; return; }
                const data = await res.json();
                token = data.token;
                currentUser = data.username;
                localStorage.setItem('adminToken', token);
                localStorage.setItem('adminUser', currentUser);
                showDashboard();
            } catch (e) { document.getElementById('loginError').textContent = e.message; }
        }

        function logout() {
            token = null;
            localStorage.removeItem('adminToken');
            localStorage.removeItem('adminUser');
            document.getElementById('dashboard').style.display = 'none';
            document.getElementById('loginPage').style.display = 'block';
        }

        async function showDashboard() {
            document.getElementById('loginPage').style.display = 'none';
            document.getElementById('dashboard').style.display = 'block';
            document.getElementById('adminUser').textContent = currentUser;
            showTab('levels');
            loadLevels(); loadCharacters(); loadWorlds(); loadAds(); loadPremium();
        }

        function showTab(name) {
            document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
            document.getElementById('tab-' + name).classList.add('active');
        }

        // Levels
        async function loadLevels() {
            try {
                const res = await api('/levels');
                const levels = await res.json();
                const tbody = document.getElementById('levelsTable');
                tbody.innerHTML = levels.map(l => '<tr><td>'+l.id+'</td><td>'+l.worldId+'</td><td>'+l.levelNumber+'</td><td>'+l.name+'</td><td><span class="badge '+(l.isActive?'badge-green':'badge-red')+'">'+(l.isActive?'Active':'Inactive')+'</span></td><td><button class="btn btn-danger" onclick="deleteLevel(\''+l.id+'\')">Delete</button></td></tr>').join('');
            } catch (e) {}
        }
        async function addLevel() {
            const body = { id: document.getElementById('lvlId').value, worldId: +document.getElementById('lvlWorld').value, levelNumber: +document.getElementById('lvlNum').value, name: document.getElementById('lvlName').value, levelJson: document.getElementById('lvlJson').value, optimalMoves: +document.getElementById('lvlOptimal').value || null };
            try {
                const res = await api('/levels', 'POST', body);
                if (res.ok) { showMsg('Level saved', 'success'); loadLevels(); } else { showMsg('Failed to save', 'error'); }
            } catch (e) { showMsg(e.message, 'error'); }
        }
        async function validateLevel() {
            const levelJson = document.getElementById('lvlJson').value;
            try {
                const res = await fetch(API + '/levels/validate', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ levelJson }) });
                const data = await res.json();
                const el = document.getElementById('lvlValidateResult');
                if (data.valid && data.solvable) { el.innerHTML = '<span class="success">Valid and solvable. Optimal moves: '+(data.optimalMoves||'N/A')+'</span>'; }
                else { el.innerHTML = '<span class="error">Invalid: '+(data.error||'not solvable')+'</span>'; }
            } catch (e) { showMsg(e.message, 'error'); }
        }
        async function deleteLevel(id) {
            if (!confirm('Delete level ' + id + '?')) return;
            try { await api('/levels/' + id, 'DELETE'); showMsg('Deleted', 'success'); loadLevels(); } catch (e) {}
        }

        // Characters
        async function loadCharacters() {
            try {
                const res = await api('/characters');
                const chars = await res.json();
                const tbody = document.getElementById('charactersTable');
                tbody.innerHTML = chars.map(c => '<tr><td>'+c.id+'</td><td>'+c.displayName+'</td><td>'+c.unlockType+'</td><td>'+c.cost+'</td><td><span class="badge '+(c.isActive?'badge-green':'badge-red')+'">'+(c.isActive?'Active':'Inactive')+'</span></td><td><button class="btn btn-danger" onclick="deleteChar(\''+c.id+'\')">Delete</button></td></tr>').join('');
            } catch (e) {}
        }
        async function addCharacter() {
            const body = { id: document.getElementById('charId').value, name: document.getElementById('charName').value, displayName: document.getElementById('charDisplayName').value, spriteUrl: document.getElementById('charSprite').value || null, unlockType: document.getElementById('charUnlock').value, cost: +document.getElementById('charCost').value, sortOrder: +document.getElementById('charSort').value };
            try { const res = await api('/characters', 'POST', body); if (res.ok) { showMsg('Character saved', 'success'); loadCharacters(); } } catch (e) {}
        }
        async function deleteChar(id) { if (!confirm('Delete character ' + id + '?')) return; try { await api('/characters/' + id, 'DELETE'); showMsg('Deleted', 'success'); loadCharacters(); } catch (e) {} }

        // Worlds
        async function loadWorlds() {
            try {
                const res = await api('/worlds');
                const worlds = await res.json();
                const tbody = document.getElementById('worldsTable');
                tbody.innerHTML = worlds.map(w => '<tr><td>'+w.worldNumber+'</td><td>'+w.themeName+'</td><td>'+w.levelStart+'-'+w.levelEnd+'</td><td>'+(w.bannerUrl?'<span class="badge badge-green">Set</span>':'<span class="badge badge-yellow">None</span>')+'</td><td>'+(w.comingSoon?'<span class="badge badge-yellow">Yes</span>':'<span class="badge badge-green">No</span>')+'</td><td><button class="btn btn-danger" onclick="deleteWorld('+w.worldNumber+')">Delete</button></td></tr>').join('');
            } catch (e) {}
        }
        async function addWorld() {
            const body = { worldNumber: +document.getElementById('worldNum').value, themeName: document.getElementById('worldTheme').value, bannerUrl: document.getElementById('worldBanner').value || null, backgroundUrl: document.getElementById('worldBg').value || null, levelStart: +document.getElementById('worldStart').value, levelEnd: +document.getElementById('worldEnd').value, comingSoon: document.getElementById('worldComingSoon').value === 'true', sortOrder: +document.getElementById('worldSort').value };
            try { const res = await api('/worlds', 'POST', body); if (res.ok) { showMsg('World saved', 'success'); loadWorlds(); } } catch (e) {}
        }
        async function deleteWorld(num) { if (!confirm('Delete world ' + num + '?')) return; try { await api('/worlds/' + num, 'DELETE'); showMsg('Deleted', 'success'); loadWorlds(); } catch (e) {} }

        // Ads
        async function loadAds() {
            try {
                const res = await api('/config/ads');
                const ads = await res.json();
                const tbody = document.getElementById('adsTable');
                tbody.innerHTML = ads.map(a => '<tr><td>'+a.placement+'</td><td><div class="toggle '+(a.enabled?'on':'')+'" onclick="toggleAd(\''+a.placement+'\','+!a.enabled+')"></div></td><td>'+a.cooldownSeconds+'</td></tr>').join('');
            } catch (e) {}
        }
        async function toggleAd(placement, enabled) {
            try { await api('/config/ads', 'PUT', { placement, enabled }); showMsg(placement + ' ' + (enabled ? 'enabled' : 'disabled'), 'success'); loadAds(); } catch (e) {}
        }

        // Premium
        async function loadPremium() {
            try {
                const res = await api('/config/premium');
                const configs = await res.json();
                const tbody = document.getElementById('premiumTable');
                tbody.innerHTML = configs.map(c => '<tr><td>'+c.key+'</td><td><input type="text" value="'+c.value+'" id="premium_'+c.key+'" style="background:#0f1117;border:1px solid #30363d;border-radius:4px;color:#e1e4e8;padding:4px 8px;font-size:13px;"></td><td><button class="btn" onclick="updatePremium(\''+c.key+'\')">Update</button></td></tr>').join('');
            } catch (e) {}
        }
        async function updatePremium(key) {
            const value = document.getElementById('premium_' + key).value;
            try { await api('/config/premium', 'PUT', { key, value }); showMsg(key + ' updated', 'success'); } catch (e) {}
        }

        // Assets
        async function uploadAsset() {
            const file = document.getElementById('assetFile').files[0];
            if (!file) { showMsg('Select a file', 'error'); return; }
            const formData = new FormData();
            formData.append('file', file);
            try {
                const res = await fetch(API + '/assets/upload', { method: 'POST', headers: { 'Authorization': 'Bearer ' + token }, body: formData });
                const data = await res.json();
                if (data.url) { document.getElementById('assetResult').innerHTML = '<span class="success">Uploaded: <a href="'+data.url+'" target="_blank" style="color:#58a6ff;">'+data.url+'</a></span>'; showMsg('Asset uploaded', 'success'); }
            } catch (e) { showMsg(e.message, 'error'); }
        }

        // Init
        if (token) { showDashboard(); }
    </script>
</body>
</html>
""".trimIndent()
