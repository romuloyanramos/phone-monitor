
import './style.css';

const app = document.querySelector('#app');

app.innerHTML = `
  <header class="topbar">
    <div>
      <span class="eyebrow">ANDROID SYSTEM</span>
      <h1>Phone Monitor</h1>
    </div>
    <div class="status">
      <span class="status-dot"></span>
      Interface ativa
    </div>
  </header>

  <main>
    <section class="welcome">
      <p class="eyebrow">PAINEL DO DISPOSITIVO</p>
      <h2>Seu aparelho,<br><span>em detalhes.</span></h2>
      <p class="muted">Monitore informações do hardware e acompanhe o desempenho do sistema.</p>
    </section>

    <section class="section">
      <div class="section-heading">
        <h2>Monitoramento</h2>
        <span class="tag">AO VIVO</span>
      </div>

      <div class="cards">
        <article class="info-card">
          <div class="card-icon">CPU</div>
          <h3>Processador</h3>
          <p id="cpu-info">Aguardando integração Android</p>
          <span class="card-note">Modelo e frequência</span>
        </article>

        <article class="info-card">
          <div class="card-icon">RAM</div>
          <h3>Memória RAM</h3>
          <p id="ram-info">Aguardando integração Android</p>
          <span class="card-note">Uso e disponibilidade</span>
        </article>

        <article class="info-card">
          <div class="card-icon">GPU</div>
          <h3>Gráficos</h3>
          <p id="gpu-info">Aguardando integração Android</p>
          <span class="card-note">Informações da GPU</span>
        </article>

        <article class="info-card">
          <div class="card-icon">BAT</div>
          <h3>Bateria</h3>
          <p id="battery-info">Consultando...</p>
          <span class="card-note">Nível da bateria</span>
        </article>

        <article class="info-card">
          <div class="card-icon">ROM</div>
          <h3>Armazenamento</h3>
          <p id="storage-info">Aguardando integração Android</p>
          <span class="card-note">Espaço disponível</span>
        </article>

        <article class="info-card">
          <div class="card-icon">SYS</div>
          <h3>Sistema</h3>
          <p id="system-info">Verificando...</p>
          <span class="card-note">Versão e dispositivo</span>
        </article>
      </div>
    </section>

    <section class="section booster">
      <div>
        <span class="eyebrow">DESEMPENHO</span>
        <h2>Game Booster</h2>
        <p class="muted">Ferramentas para acompanhar o desempenho durante os jogos.</p>
      </div>
      <button id="booster-button">Abrir ferramentas</button>
      <p id="booster-message" class="card-note"></p>
    </section>

    <section class="section">
      <h2>Sobre o dispositivo</h2>
      <div class="device-panel">
        <p>Modelo: <strong id="device-model">Consultando...</strong></p>
        <p>Plataforma: <strong>Android</strong></p>
        <p>Dados nativos: <strong id="native-status">Aguardando integração</strong></p>
      </div>
    </section>
  </main>

  <footer>Dev: tom</footer>

  <button class="edge-handle" id="edge-handle" aria-label="Abrir painel Phone Monitor"></button>

  <aside class="floating-panel" id="floating-panel" aria-hidden="true">
    <button class="close-panel" id="close-panel" aria-label="Fechar painel">×</button>
    <span class="eyebrow">PHONE MONITOR</span>
    <h2>Painel rápido</h2>
    <p>O painel flutuante nativo será integrado na próxima etapa.</p>
  </aside>
`;

const systemInfo = document.querySelector('#system-info');
const deviceModel = document.querySelector('#device-model');
const batteryInfo = document.querySelector('#battery-info');
const nativeStatus = document.querySelector('#native-status');

systemInfo.textContent = navigator.userAgent.includes('Android')
  ? 'Android detectado'
  : 'Prévia no navegador';

deviceModel.textContent = navigator.userAgent;
nativeStatus.textContent = 'Interface web carregada';

if ('getBattery' in navigator) {
  navigator.getBattery().then((battery) => {
    const updateBattery = () => {
      batteryInfo.textContent = `${Math.round(battery.level * 100)}%`;
    };

    updateBattery();
    battery.addEventListener('levelchange', updateBattery);
  }).catch(() => {
    batteryInfo.textContent = 'Indisponível';
  });
} else {
  batteryInfo.textContent = 'Disponível na integração nativa';
}

const panel = document.querySelector('#floating-panel');

function togglePanel(open) {
  panel.classList.toggle('visible', open);
  panel.setAttribute('aria-hidden', String(!open));
}

document.querySelector('#edge-handle').addEventListener('click', () => {
  togglePanel(true);
});

document.querySelector('#close-panel').addEventListener('click', () => {
  togglePanel(false);
});

document.querySelector('#booster-button').addEventListener('click', () => {
  document.querySelector('#booster-message').textContent =
    'As ferramentas nativas de desempenho serão integradas nas próximas etapas.';
});
