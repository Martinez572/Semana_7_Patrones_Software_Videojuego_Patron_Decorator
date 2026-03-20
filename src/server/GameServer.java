package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import model.*;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// Servidor HTTP simple que sirve el frontend y maneja el héroe
public class GameServer {

    // Héroe actual (se va decorando con el equipamiento)
    private static Hero currentHero = new BaseHero("Guerrero");

    public static void start() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Ruta principal - sirve el HTML
        server.createContext("/", GameServer::handleHome);

        // Ruta para equipar al héroe
        server.createContext("/equip", GameServer::handleEquip);

        // Ruta para ver las stats del héroe en JSON
        server.createContext("/stats", GameServer::handleStats);

        // Ruta para reiniciar al héroe
        server.createContext("/reset", GameServer::handleReset);

        // Ruta para simular combate
        server.createContext("/combat", GameServer::handleCombat);

        server.start();
        System.out.println("Servidor iniciado en http://localhost:8080");
    }

    // Parsea los parámetros de la URL (?key=value&key2=value2)
    private static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null) return params;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=");
            if (kv.length == 2) params.put(kv[0], kv[1]);
        }
        return params;
    }

    // Envía una respuesta HTTP
    private static void sendResponse(HttpExchange exchange, int code, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }

    // Sirve la página principal
    private static void handleHome(HttpExchange exchange) throws IOException {
        String html = buildHTML();
        sendResponse(exchange, 200, html, "text/html");
    }

    // Equipa al héroe con el item seleccionado
    private static void handleEquip(HttpExchange exchange) throws IOException {
    URI uri = exchange.getRequestURI();
    Map<String, String> params = parseQuery(uri.getQuery());
    String item = params.getOrDefault("item", "");
    String name = params.getOrDefault("name", "Item");

    switch (item) {
        // Piezas de armadura individuales
        case "helmet":
            currentHero = new ArmorDecorator(currentHero, "Casco", name, 8, 15);
            break;
        case "chest":
            currentHero = new ArmorDecorator(currentHero, "Pechera", name, 15, 30);
            break;
        case "legs":
            currentHero = new ArmorDecorator(currentHero, "Pantalón", name, 10, 20);
            break;
        case "boots":
            currentHero = new ArmorDecorator(currentHero, "Botas", name, 5, 10);
            break;
        case "weapon":
            currentHero = new WeaponDecorator(currentHero, name, 25);
            break;
        case "power":
            currentHero = new PowerDecorator(currentHero, name);
            break;
        case "buff":
            currentHero = new BuffDecorator(currentHero, name);
            break;
    }
    sendResponse(exchange, 200, heroToJson(), "application/json");
}

    // Devuelve las stats actuales como JSON
    private static void handleStats(HttpExchange exchange) throws IOException {
        sendResponse(exchange, 200, heroToJson(), "application/json");
    }

    // Reinicia al héroe base
    private static void handleReset(HttpExchange exchange) throws IOException {
        currentHero = new BaseHero("Guerrero");
        sendResponse(exchange, 200, heroToJson(), "application/json");
    }

    // Simula un combate contra un enemigo
    private static void handleCombat(HttpExchange exchange) throws IOException {
    URI uri = exchange.getRequestURI();
    Map<String, String> params = parseQuery(uri.getQuery());
    String enemyId = params.getOrDefault("enemy", "1");

    String enemyName;
    int enemyHealth, enemyAttack, enemyDefense;

    switch (enemyId) {
        case "2":
            enemyName = "Caballero Oscuro";
            enemyHealth = 220;
            enemyAttack = 28;
            enemyDefense = 18;
            break;
        case "3":
            enemyName = "Dragón Anciano";
            enemyHealth = 400;
            enemyAttack = 45;
            enemyDefense = 30;
            break;
        default:
            enemyName = "Duende";
            enemyHealth = 80;
            enemyAttack = 12;
            enemyDefense = 4;
            break;
    }

    int heroMaxHealth = currentHero.getHealth();
    int enemyMaxHealth = enemyHealth;
    int heroHealth = heroMaxHealth;
    int rounds = 0;

    // Guardamos cada ronda como JSON para animarla en el frontend
    StringBuilder rounds_json = new StringBuilder();
    rounds_json.append("[");

    while (heroHealth > 0 && enemyHealth > 0 && rounds < 30) {
        rounds++;
        int heroDmg = Math.max(1, currentHero.getAttack() - enemyDefense);
        int enemyDmg = Math.max(1, enemyAttack - currentHero.getDefense());

        enemyHealth = Math.max(0, enemyHealth - heroDmg);
        heroHealth  = Math.max(0, heroHealth  - enemyDmg);

        if (rounds > 1) rounds_json.append(",");
        rounds_json.append("{")
            .append("\"round\":").append(rounds).append(",")
            .append("\"heroDmg\":").append(heroDmg).append(",")
            .append("\"enemyDmg\":").append(enemyDmg).append(",")
            .append("\"heroHp\":").append(heroHealth).append(",")
            .append("\"enemyHp\":").append(enemyHealth)
            .append("}");

        if (heroHealth <= 0 || enemyHealth <= 0) break;
    }
    rounds_json.append("]");

    String result = enemyHealth <= 0 ? "VICTORIA" : heroHealth <= 0 ? "DERROTA" : "EMPATE";

    String json = "{"
        + "\"result\":\"" + result + "\","
        + "\"enemy\":\"" + enemyName + "\","
        + "\"heroName\":\"" + currentHero.getName() + "\","
        + "\"heroMaxHp\":" + heroMaxHealth + ","
        + "\"enemyMaxHp\":" + enemyMaxHealth + ","
        + "\"rounds\":" + rounds_json.toString()
        + "}";

    sendResponse(exchange, 200, json, "application/json");
}
    

    // Convierte el héroe actual a JSON
    private static String heroToJson() {
        return "{\"name\":\"" + currentHero.getName() + "\","
             + "\"attack\":" + currentHero.getAttack() + ","
             + "\"defense\":" + currentHero.getDefense() + ","
             + "\"health\":" + currentHero.getHealth() + ","
             + "\"description\":\"" + currentHero.getDescription() + "\"}";
    }

    // Construye el HTML completo de la interfaz
    private static String buildHTML() {
    return "<!DOCTYPE html><html lang='es'><head>"
         + "<meta charset='UTF-8'>"
         + "<meta name='viewport' content='width=device-width, initial-scale=1.0'>"
         + "<title>RPG Decorator</title>"
         + "<style>"
         + "* { box-sizing:border-box; margin:0; padding:0; }"
         + "body { font-family:'Segoe UI',sans-serif; background:#1a1a2e; color:#eee; padding:20px; }"
         + "h1 { text-align:center; color:#e94560; margin-bottom:24px; font-size:1.8rem; }"
         + ".container { max-width:960px; margin:0 auto; }"
         + ".card { background:#16213e; border-radius:12px; padding:20px; margin-bottom:16px; border:1px solid #0f3460; }"
         + ".card h2 { color:#e94560; margin-bottom:16px; font-size:1rem; }"
         + ".stats { display:grid; grid-template-columns:repeat(3,1fr); gap:10px; margin-bottom:12px; }"
         + ".stat { background:#0f3460; border-radius:8px; padding:12px; text-align:center; }"
         + ".stat-value { font-size:1.6rem; font-weight:bold; color:#e94560; }"
         + ".stat-label { font-size:0.75rem; color:#aaa; margin-top:2px; }"
         + ".section-title { color:#aaa; font-size:0.8rem; margin-bottom:10px; margin-top:16px; border-bottom:1px solid #0f3460; padding-bottom:6px; }"
         + ".equip-grid { display:grid; grid-template-columns:repeat(2,1fr); gap:12px; }"
         + ".equip-grid-4 { display:grid; grid-template-columns:repeat(4,1fr); gap:10px; }"
         + ".equip-card { background:#0f3460; border-radius:8px; padding:12px; }"
         + ".equip-card h3 { margin-bottom:8px; font-size:0.85rem; }"
         + "select { width:100%; padding:7px; border-radius:6px; background:#1a1a2e; color:#eee; border:1px solid #e94560; margin-bottom:8px; font-size:0.82rem; }"
         + ".btn { width:100%; padding:8px; border:none; border-radius:6px; cursor:pointer; font-weight:bold; font-size:0.82rem; transition:opacity 0.2s; }"
         + ".btn:hover { opacity:0.85; }"
         + ".btn-equip { background:#e94560; color:white; }"
         + ".btn-equip-armor { background:#5555cc; color:white; }"
         + ".btn-combat { background:#f5a623; color:#1a1a2e; margin-bottom:8px; }"
         + ".btn-reset { background:#444; color:white; }"
         + ".enemy-grid { display:grid; grid-template-columns:repeat(3,1fr); gap:10px; margin-bottom:14px; }"
         + ".enemy-card { background:#0f3460; border-radius:8px; padding:12px; text-align:center; cursor:pointer; border:2px solid transparent; transition:border 0.2s; }"
         + ".enemy-card:hover { border-color:#f5a623; }"
         + ".enemy-card.selected { border-color:#e94560; }"
         + ".enemy-name { font-weight:bold; font-size:0.95rem; margin-bottom:6px; }"
         + ".enemy-stats { font-size:0.75rem; color:#aaa; line-height:1.6; }"
         + ".enemy-level { font-size:0.7rem; padding:2px 8px; border-radius:10px; margin-bottom:6px; display:inline-block; }"
         + ".lvl1 { background:#1a4a1a; color:#4caf50; }"
         + ".lvl2 { background:#4a3000; color:#f5a623; }"
         + ".lvl3 { background:#4a1a1a; color:#e94560; }"
         + ".desc { font-size:0.73rem; color:#888; margin-top:8px; line-height:1.6; }"
         + "@media(max-width:600px){ .equip-grid-4{grid-template-columns:repeat(2,1fr);} .equip-grid{grid-template-columns:1fr;} .enemy-grid{grid-template-columns:1fr;} }"
         + "</style></head><body>"
         + "<h1>⚔️ Sistema RPG — Patrón Decorator</h1>"
         + "<div class='container'>"

         // Stats del héroe
         + "<div class='card'>"
         + "<h2>🧙 Estado del Héroe</h2>"
         + "<div class='stats'>"
         + "<div class='stat'><div class='stat-value' id='attack'>-</div><div class='stat-label'>⚔️ Ataque</div></div>"
         + "<div class='stat'><div class='stat-value' id='defense'>-</div><div class='stat-label'>🛡️ Defensa</div></div>"
         + "<div class='stat'><div class='stat-value' id='health'>-</div><div class='stat-label'>❤️ Vida</div></div>"
         + "</div>"
         + "<div class='desc' id='description'></div>"
         + "</div>"

         // Equipamiento - Armadura
         + "<div class='card'>"
         + "<h2>🎒 Equipar al Héroe</h2>"
         + "<div class='section-title'>🛡️ Armadura — elige cada pieza por separado</div>"
         + "<div class='equip-grid-4'>"

         + "<div class='equip-card'><h3>⛑️ Casco</h3>"
         + "<select id='helmet-select'>"
         + "<option>Yelmo de Hierro</option>"
         + "<option>Capucha de Cuero</option>"
         + "<option>Casco de Acero</option>"
         + "<option>Yelmo de Caballero</option>"
         + "<option>Corona de Dragón</option>"
         + "</select>"
         + "<button class='btn btn-equip-armor' onclick='equip(\"helmet\",\"helmet-select\")'>Equipar</button></div>"

         + "<div class='equip-card'><h3>🥋 Pechera</h3>"
         + "<select id='chest-select'>"
         + "<option>Túnica de Tela</option>"
         + "<option>Peto de Cuero</option>"
         + "<option>Cota de Malla</option>"
         + "<option>Peto de Acero</option>"
         + "<option>Pechera de Dragón</option>"
         + "</select>"
         + "<button class='btn btn-equip-armor' onclick='equip(\"chest\",\"chest-select\")'>Equipar</button></div>"

         + "<div class='equip-card'><h3>👖 Pantalones</h3>"
         + "<select id='legs-select'>"
         + "<option>Pantalón de Tela</option>"
         + "<option>Calzas de Cuero</option>"
         + "<option>Grebas de Malla</option>"
         + "<option>Grebas de Acero</option>"
         + "<option>Pantalón de Dragón</option>"
         + "</select>"
         + "<button class='btn btn-equip-armor' onclick='equip(\"legs\",\"legs-select\")'>Equipar</button></div>"

         + "<div class='equip-card'><h3>👢 Botas</h3>"
         + "<select id='boots-select'>"
         + "<option>Sandalias</option>"
         + "<option>Botas de Cuero</option>"
         + "<option>Botas de Malla</option>"
         + "<option>Botas de Acero</option>"
         + "<option>Botas de Dragón</option>"
         + "</select>"
         + "<button class='btn btn-equip-armor' onclick='equip(\"boots\",\"boots-select\")'>Equipar</button></div>"

         + "</div>"

         // Arma, Poder, Buff
         + "<div class='section-title' style='margin-top:20px'>⚔️ Otras piezas</div>"
         + "<div class='equip-grid'>"

         + "<div class='equip-card'><h3>⚔️ Arma</h3>"
         + "<select id='weapon-select'>"
         + "<option>Daga de Hierro</option>"
         + "<option>Espada Corta</option>"
         + "<option>Espada Larga</option>"
         + "<option>Hacha de Batalla</option>"
         + "<option>Mandoble Pesado</option>"
         + "<option>Lanza del Alba</option>"
         + "<option>Martillo de Guerra</option>"
         + "</select>"
         + "<button class='btn btn-equip' onclick='equip(\"weapon\",\"weapon-select\")'>Equipar Arma</button></div>"

         + "<div class='equip-card'><h3>✨ Poder Mágico</h3>"
         + "<select id='power-select'>"
         + "<option>Flecha de Hielo</option>"
         + "<option>Bola de Fuego</option>"
         + "<option>Rayo Eléctrico</option>"
         + "<option>Escudo Arcano</option>"
         + "<option>Maldición Oscura</option>"
         + "<option>Tormenta Sagrada</option>"
         + "</select>"
         + "<button class='btn btn-equip' onclick='equip(\"power\",\"power-select\")'>Agregar Poder</button></div>"

         + "<div class='equip-card'><h3>⚡ Buff Temporal</h3>"
         + "<select id='buff-select'>"
         + "<option>Concentración</option>"
         + "<option>Segundo Aire</option>"
         + "<option>Furia de Combate</option>"
         + "<option>Piel de Piedra</option>"
         + "<option>Velocidad Extrema</option>"
         + "<option>Furia Berserker</option>"
         + "</select>"
         + "<button class='btn btn-equip' onclick='equip(\"buff\",\"buff-select\")'>Activar Buff</button></div>"

         + "</div></div>"

         // Enemigos y combate
         + "<div class='card'>"
         + "<h2>👹 Elegir Enemigo</h2>"
         + "<div class='enemy-grid'>"

         + "<div class='enemy-card selected' id='enemy-1' onclick='selectEnemy(1)'>"
         + "<div class='enemy-level lvl1'>Nivel 1 — Fácil</div>"
         + "<div class='enemy-name'>Duende</div>"
         + "<div class='enemy-stats'>❤️ 80 HP<br>⚔️ 12 ATQ<br>🛡️ 4 DEF</div>"
         + "</div>"

         + "<div class='enemy-card' id='enemy-2' onclick='selectEnemy(2)'>"
         + "<div class='enemy-level lvl2'>Nivel 2 — Medio</div>"
         + "<div class='enemy-name'>Caballero Oscuro</div>"
         + "<div class='enemy-stats'>❤️ 220 HP<br>⚔️ 28 ATQ<br>🛡️ 18 DEF</div>"
         + "</div>"

         + "<div class='enemy-card' id='enemy-3' onclick='selectEnemy(3)'>"
         + "<div class='enemy-level lvl3'>Nivel 3 — Difícil</div>"
         + "<div class='enemy-name'>Dragón Anciano</div>"
         + "<div class='enemy-stats'>❤️ 400 HP<br>⚔️ 45 ATQ<br>🛡️ 30 DEF</div>"
         + "</div>"

         + "</div>"
         + "<button class='btn btn-combat' id='btnCombat' onclick='simulate()'>⚔️ ¡Iniciar Combate!</button>"
         + "<button class='btn btn-reset' onclick='reset()' style='margin-top:8px'>🔄 Reiniciar Héroe</button>"

         // Arena de combate
         + "<div id='arena' style='display:none; margin-top:20px;'>"
         + "<div style='display:grid; grid-template-columns:1fr 1fr; gap:20px; margin-bottom:16px;'>"

         // Barra héroe
         + "<div>"
         + "<div style='display:flex; justify-content:space-between; margin-bottom:4px;'>"
         + "<span style='font-size:0.85rem; font-weight:bold;' id='heroLabel'>Guerrero</span>"
         + "<span style='font-size:0.85rem; color:#e94560;' id='heroHpText'>100 / 100</span>"
         + "</div>"
         + "<div style='background:#0a0a1a; border-radius:20px; height:22px; overflow:hidden;'>"
         + "<div id='heroBar' style='height:100%; width:100%; background:#e94560; border-radius:20px; transition:width 0.4s ease;'></div>"
         + "</div>"
         + "</div>"

         // Barra enemigo
         + "<div>"
         + "<div style='display:flex; justify-content:space-between; margin-bottom:4px;'>"
         + "<span style='font-size:0.85rem; font-weight:bold;' id='enemyLabel'>Enemigo</span>"
         + "<span style='font-size:0.85rem; color:#4caf50;' id='enemyHpText'>100 / 100</span>"
         + "</div>"
         + "<div style='background:#0a0a1a; border-radius:20px; height:22px; overflow:hidden;'>"
         + "<div id='enemyBar' style='height:100%; width:100%; background:#4caf50; border-radius:20px; transition:width 0.4s ease;'></div>"
         + "</div>"
         + "</div>"

         + "</div>"

         // Log de rondas
         + "<div id='combatLog' style='background:#0a0a1a; border-radius:8px; padding:12px; font-size:0.82rem; font-family:monospace; height:180px; overflow-y:auto;'></div>"

         // Resultado
         + "<div id='combatResult' style='text-align:center; font-size:1.4rem; font-weight:bold; margin-top:12px; display:none;'></div>"
         + "</div>"
         + "</div>"

         + "</div>"

         // JavaScript
         + "<script>"
         + "var selectedEnemy=1;"
         + "var heroMaxHp=100, enemyMaxHp=100;"

         + "function selectEnemy(n){"
         + "  selectedEnemy=n;"
         + "  document.querySelectorAll('.enemy-card').forEach(function(c){ c.classList.remove('selected'); });"
         + "  document.getElementById('enemy-'+n).classList.add('selected');"
         + "  document.getElementById('arena').style.display='none';"
         + "  document.getElementById('combatResult').style.display='none';"
         + "}"

         + "async function loadStats(){"
         + "  var r=await fetch('/stats'); var d=await r.json();"
         + "  document.getElementById('attack').textContent=d.attack;"
         + "  document.getElementById('defense').textContent=d.defense;"
         + "  document.getElementById('health').textContent=d.health;"
         + "  document.getElementById('description').textContent=d.description;"
         + "}"

         + "async function equip(type,sel){"
         + "  var name=encodeURIComponent(document.getElementById(sel).value);"
         + "  await fetch('/equip?item='+type+'&name='+name);"
         + "  loadStats();"
         + "}"

         + "function setBar(id, current, max){"
         + "  var pct=Math.max(0, Math.round(current/max*100));"
         + "  document.getElementById(id).style.width=pct+'%';"
         + "}"

         + "function addLog(msg, color){"
         + "  var log=document.getElementById('combatLog');"
         + "  var line=document.createElement('div');"
         + "  line.style.color=color||'#eee';"
         + "  line.style.padding='2px 0';"
         + "  line.style.borderBottom='1px solid #111';"
         + "  line.textContent=msg;"
         + "  log.appendChild(line);"
         + "  log.scrollTop=log.scrollHeight;"
         + "}"

         + "async function simulate(){"
         + "  var btn=document.getElementById('btnCombat');"
         + "  btn.disabled=true;"
         + "  btn.textContent='Combatiendo...';"
         + "  var r=await fetch('/combat?enemy='+selectedEnemy);"
         + "  var d=await r.json();"
         + "  heroMaxHp=d.heroMaxHp;"
         + "  enemyMaxHp=d.enemyMaxHp;"
         + "  document.getElementById('arena').style.display='block';"
         + "  document.getElementById('combatResult').style.display='none';"
         + "  document.getElementById('combatLog').innerHTML='';"
         + "  document.getElementById('heroLabel').textContent=d.heroName;"
         + "  document.getElementById('enemyLabel').textContent=d.enemy;"
         + "  document.getElementById('heroHpText').textContent=heroMaxHp+' / '+heroMaxHp;"
         + "  document.getElementById('enemyHpText').textContent=enemyMaxHp+' / '+enemyMaxHp;"
         + "  setBar('heroBar', heroMaxHp, heroMaxHp);"
         + "  setBar('enemyBar', enemyMaxHp, enemyMaxHp);"
         + "  var rounds=d.rounds;"
         + "  var delay=rounds.length>15?300:600;"
         + "  for(var i=0; i<rounds.length; i++){"
         + "    await new Promise(function(res){ setTimeout(res,delay); });"
         + "    var rnd=rounds[i];"
         + "    addLog('⚔️ Ronda '+rnd.round+': '+d.heroName+' ataca — causa '+rnd.heroDmg+' daño','#f5a623');"
         + "    document.getElementById('enemyHpText').textContent=rnd.enemyHp+' / '+enemyMaxHp;"
         + "    setBar('enemyBar', rnd.enemyHp, enemyMaxHp);"
         + "    await new Promise(function(res){ setTimeout(res,delay/2); });"
         + "    if(rnd.enemyHp>0){"
         + "      addLog('🗡️ '+d.enemy+' contraataca — causa '+rnd.enemyDmg+' daño','#e94560');"
         + "      document.getElementById('heroHpText').textContent=rnd.heroHp+' / '+heroMaxHp;"
         + "      setBar('heroBar', rnd.heroHp, heroMaxHp);"
         + "    }"
         + "  }"
         + "  var res=document.getElementById('combatResult');"
         + "  res.style.display='block';"
         + "  if(d.result==='VICTORIA'){ res.style.color='#0f9'; res.textContent='¡VICTORIA!'; }"
         + "  else if(d.result==='DERROTA'){ res.style.color='#e94560'; res.textContent='DERROTA'; }"
         + "  else { res.style.color='#f5a623'; res.textContent='EMPATE'; }"
         + "  btn.disabled=false;"
         + "  btn.textContent='⚔️ ¡Iniciar Combate!';"
         + "}"

         + "async function reset(){"
         + "  await fetch('/reset'); loadStats();"
         + "  document.getElementById('arena').style.display='none';"
         + "  document.getElementById('combatResult').style.display='none';"
         + "  document.getElementById('combatLog').innerHTML='';"
         + "}"

         + "loadStats();"
         + "</script>"
         + "</body></html>";
}
}