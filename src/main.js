
import './style.css';
import { registerPlugin } from '@capacitor/core';

const Hardware = registerPlugin('Hardware');

const app = document.querySelector('#app');

app.innerHTML = `
  <div class="app-shell">
    <header class="app-header">
      <div class="brand">
        <div class="brand-icon">
          <svg viewBox="0 0 48 48" fill="none">
            <rect x="11" y="4" width="26" height="40" rx="6" stroke="currentColor" stroke-width="3"/>
            <path d="M15 25h6l4-9 5 17 4-8h4" stroke="#35B8FF" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <div>
          <h1>Phone <span>Monitor</span></h1>
          <p>Monitoramento do dispositivo</p>
        </div>
      </div>
      <button class="settings-button" data-page="settings" aria-label="Configurações">⚙</button>
    </header>

    <main>
      <section class="page active" id="page-home">
        <div class="welcome">
          <span class="eyebrow">PAINEL PRINCIPAL</span>
          <h2>Desempenho do<br><span>seu Android.</span></h2>
          <p>Acompanhe as informações do seu dispositivo.</p>
        </div>

        <div class="section-title">
          <h3>Hardware</h3>
          <span class="live-label"><i></i> <span id="monitor-status">CONECTANDO</span></span>
        </div>

        <div class="hardware-grid">
          <article class="hardware-card cpu">
            <div class="meter-icon">CPU</div>
            <div class="meter-content">
              <h4>Processador</h4>
              <strong id="cpu-info">Consultando...</strong>
              <small id="cpu-detail">Aguardando Android</small>
            </div>
          </article>

          <article class="hardware-card gpu">
            <div class="meter-icon">GPU</div>
            <div class="meter-content">
              <h4>Gráficos</h4>
              <strong id="gpu-info">Indisponível</strong>
              <small>Identificação não integrada</small>
            </div>
          </article>

          <article class="hardware-card ram">
            <div class="meter-icon">RAM</div>
            <div class="meter-content">
              <h4>Memória</h4>
              <strong id="ram-info">Consultando...</strong>
              <small id="ram-detail">Aguardando Android</small>
            </div>
          </article>

          <article class="hardware-card storage">
            <div class="meter-icon">ROM</div>
            <div class="meter-content">
              <h4>Armazenamento</h4>
              <strong id="storage-info">Consultando...</strong>
              <small id="storage-detail">Aguardando Android</small>
            </div>
          </article>
        </div>

        <section class="floating-section">
          <div class="floating-symbol">▣</div>
          <div class="floating-description">
            <h3>Janela flutuante</h3>
            <p>Atalho lateral sobre outros aplicativos.</p>
          </div>
          <button id="floating-button" class="primary-button">Ativar</button>
        </section>

        <div class="section-title device-heading">
          <h3>Seu dispositivo</h3>
        </div>

        <section class="device-card">
          <div class="device-item">
            <span class="device-symbol">▣</span>
            <div>
              <small>Modelo</small>
              <strong id="device-model">Consultando...</strong>
            </div>
          </div>

          <div class="device-item">
            <span class="device-symbol green">◉</span>
            <div>
              <small>Sistema</small>
              <strong id="system-info">Consultando...</strong>
            </div>
          </div>

          <div class="device-item">
            <span class="device-symbol purple">ϟ</span>
            <div>
              <small>Bateria</small>
              <strong id="battery-info">Consultando...</strong>
            </div>
          </div>
        </section>
      </section>

      <section class="page" id="page-graphs">
        <div class="page-heading">
          <span class="eyebrow">ANÁLISE</span>
          <h2>Gráficos</h2>
          <p>Acompanhe o desempenho do aparelho.</p>
        </div>
        <div class="empty-card">
          <div class="empty-icon">▥</div>
          <h3>Gráficos de desempenho</h3>
          <p>A coleta de dados está sendo integrada. Os gráficos serão ativados em uma próxima etapa.</p>
        </div>
      </section>

      <section class="page" id="page-settings">
        <div class="page-heading">
          <span class="eyebrow">PERSONALIZAÇÃO</span>
          <h2>Configurações</h2>
          <p>Opções do Phone Monitor.</p>
        </div>

        <div class="settings-card">
          <div>
            <strong>Janela flutuante</strong>
            <p>Atalho lateral sobre outros aplicativos.</p>
          </div>
          <span class="setting-status" id="floating-status">Desativada</span>
        </div>

        <div class="settings-card">
          <div>
            <strong>Game Booster</strong>
            <p>Ferramentas de acompanhamento de jogos.</p>
          </div>
          <span class="setting-status">Em desenvolvimento</span>
        </div>
      </section>

      <section class="page" id="page-about">
        <div class="page-heading">
          <span class="eyebrow">INFORMAÇÕES</span>
          <h2>Sobre</h2>
        </div>
        <div class="about-card">
          <div class="large-logo">PM</div>
          <h3>Phone Monitor</h3>
          <p>Monitoramento de hardware e desempenho Android.</p>
          <span class="version">Versão 1.0.0</span>
          <div class="developer">Desenvolvido por <strong>tom</strong></div>
        </div>
      </section>
    </main>

    <nav class="bottom-nav">
      <button class="nav-button active" data-page="home">
        <span>⌂</span><small>Início</small>
      </button>
      <button class="nav-button" data-page="graphs">
        <span>▥</span><small>Gráficos</small>
      </button>
      <button class="nav-button" data-page="settings">
        <span>⚙</span><small>Config.</small>
      </button>
      <button class="nav-button" data-page="about">
        <span>ⓘ</span><small>Sobre</small>
      </button>
    </nav>

    <footer>Dev: tom</footer>
  </div>

  <div class="toast" id="toast"></div>
`;

const pages = ['home', 'graphs', 'settings', 'about'];

function openPage(name) {
  pages.forEach((page) => {
    document.querySelector(`#page-${page}`).classList.toggle('active', page === name);
  });

  document.querySelectorAll('[data-page]').forEach((button) => {
    button.classList.toggle('active', button.dataset.page === name);
  });
}

document.querySelectorAll('[data-page]').forEach((button) => {
  button.addEventListener('click', () => openPage(button.dataset.page));
});

const toast = document.querySelector('#toast');
let toastTimeout;

function showToast(message) {
  toast.textContent = message;
  toast.classList.add('visible');

  clearTimeout(toastTimeout);
  toastTimeout = setTimeout(() => {
    toast.classList.remove('visible');
  }, 3000);
}

let overlayActive = false;
const floatingButton = document.querySelector('#floating-button');

floatingButton.addEventListener('click', async () => {
  floatingButton.disabled = true;

  try {
    if (!overlayActive) {
      const result = await Hardware.startOverlay();

      if (result.permissionRequired) {
        showToast('Autorize a sobreposição e depois toque em Ativar novamente.');
        return;
      }

      if (result.started) {
        overlayActive = true;
        floatingButton.textContent = 'Parar';
        setText('floating-status', 'Ativa');
        showToast('Atalho flutuante iniciado!');
      }
    } else {
      const result = await Hardware.stopOverlay();

      if (result.stopped) {
        overlayActive = false;
        floatingButton.textContent = 'Ativar';
        setText('floating-status', 'Desativada');
        showToast('Atalho flutuante encerrado.');
      }
    }
  } catch (error) {
    console.error('Erro na janela flutuante:', error);
    showToast('Não foi possível iniciar. Verifique a permissão.');
  } finally {
    floatingButton.disabled = false;
  }
});

function formatBytes(bytes) {
  if (!Number.isFinite(bytes) || bytes < 0) return 'Indisponível';

  const gb = bytes / (1024 ** 3);
  return `${gb.toFixed(2)} GB`;
}

function setText(id, value) {
  const element = document.getElementById(id);
  if (element) element.textContent = value;
}

async function updateHardware() {
  try {
    const info = await Hardware.getInfo();
    const cpu = await Hardware.getCpuInfo();

    setText('monitor-status', 'CONECTADO');

    const cpuName = cpu.model && cpu.model !== 'Indisponível'
      ? cpu.model
      : `${info.manufacturer} ${info.model}`;

    setText('cpu-info', cpuName || 'Indisponível');
    setText('cpu-detail', `${cpu.cores || info.processors} núcleos disponíveis`);

    setText(
      'ram-info',
      `${formatBytes(info.ramUsed)} / ${formatBytes(info.ramTotal)}`
    );

    setText('ram-detail', `${formatBytes(info.ramAvailable)} disponíveis`);

    setText(
      'storage-info',
      `${formatBytes(info.storageUsed)} / ${formatBytes(info.storageTotal)}`
    );

    setText('storage-detail', `${formatBytes(info.storageFree)} livres`);
    setText('device-model', `${info.manufacturer} ${info.model}`);
    setText('system-info', `Android ${info.androidVersion}`);

    setText(
      'battery-info',
      info.battery >= 0 ? `${info.battery}%` : 'Indisponível'
    );

  } catch (error) {
    console.error('Erro ao consultar hardware:', error);
    setText('monitor-status', 'ERRO DE CONEXÃO');
    setText('cpu-info', 'Indisponível');
    setText('cpu-detail', 'Falha na integração nativa');
    setText('ram-info', 'Indisponível');
    setText('ram-detail', 'Falha na leitura');
    setText('storage-info', 'Indisponível');
    setText('storage-detail', 'Falha na leitura');
    setText('device-model', 'Indisponível');
    setText('system-info', 'Indisponível');
    setText('battery-info', 'Indisponível');
  }
}

updateHardware();
setInterval(updateHardware, 5000);
