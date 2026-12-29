
import './style.css';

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
          <span class="live-label"><i></i> MONITORAMENTO</span>
        </div>

        <div class="hardware-grid">
          <article class="hardware-card cpu">
            <div class="meter-icon">CPU</div>
            <div class="meter-content">
              <h4>Processador</h4>
              <strong id="cpu-info">--</strong>
              <small>Dados aguardando integração</small>
            </div>
          </article>

          <article class="hardware-card gpu">
            <div class="meter-icon">GPU</div>
            <div class="meter-content">
              <h4>Gráficos</h4>
              <strong id="gpu-info">--</strong>
              <small>Dados aguardando integração</small>
            </div>
          </article>

          <article class="hardware-card ram">
            <div class="meter-icon">RAM</div>
            <div class="meter-content">
              <h4>Memória</h4>
              <strong id="ram-info">--</strong>
              <small>Dados aguardando integração</small>
            </div>
          </article>

          <article class="hardware-card storage">
            <div class="meter-icon">ROM</div>
            <div class="meter-content">
              <h4>Armazenamento</h4>
              <strong id="storage-info">--</strong>
              <small>Dados aguardando integração</small>
            </div>
          </article>
        </div>

        <section class="floating-section">
          <div class="floating-symbol">▣</div>
          <div class="floating-description">
            <h3>Janela flutuante</h3>
            <p>Acesse informações sobre outros aplicativos.</p>
          </div>
          <button id="floating-button" class="primary-button">Iniciar</button>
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
              <strong id="system-info">Android</strong>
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
          <p>Os gráficos serão ativados quando a integração nativa estiver pronta.</p>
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
          <span class="setting-status">Integração pendente</span>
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
  }, 2600);
}

document.querySelector('#floating-button').addEventListener('click', () => {
  showToast('A janela flutuante nativa será ativada na próxima etapa.');
});

document.querySelector('#device-model').textContent =
  navigator.userAgent.includes('Android') ? 'Android detectado' : 'Prévia no navegador';

document.querySelector('#system-info').textContent =
  navigator.userAgent.includes('Android') ? 'Android' : 'Navegador';

if ('getBattery' in navigator) {
  navigator.getBattery().then((battery) => {
    const updateBattery = () => {
      document.querySelector('#battery-info').textContent =
        `${Math.round(battery.level * 100)}%`;
    };

    updateBattery();
    battery.addEventListener('levelchange', updateBattery);
  }).catch(() => {
    document.querySelector('#battery-info').textContent = 'Indisponível';
  });
} else {
  document.querySelector('#battery-info').textContent = 'Integração pendente';
}
