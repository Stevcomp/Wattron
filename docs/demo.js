(() => {
  'use strict';

  const STORAGE_KEY = 'wattron-portfolio-demo-v2';
  const FREIGHT_PER_KM = 6.75;
  const money = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
  const equipment = [
    { id: 'trt-65', name: 'Trator de esteiras', brand: 'Wattron Pro', model: 'DE-65', category: 'Terraplanagem', daily: 1250, total: 3, available: 2, type: 'excavator', image: 'images/equipamento-trator.jpg', detail: 'Tração e estabilidade para movimentação de solo em obras de médio e grande porte.', specs: [['Potência', '165 hp'], ['Peso operacional', '20,1 t'], ['Largura da lâmina', '3,2 m']] },
    { id: 'emp-25', name: 'Empilhadeira elétrica', brand: 'Wattron Move', model: 'EM-25', category: 'Movimentação de cargas', daily: 430, total: 4, available: 4, type: 'forklift', detail: 'Movimentação eficiente de cargas em ambientes industriais e centros de distribuição.', specs: [['Capacidade', '2.500 kg'], ['Elevação máxima', '4,8 m'], ['Alimentação', 'Elétrica']] },
    { id: 'per-80', name: 'Perfuratriz industrial', brand: 'Wattron Drill', model: 'PF-80', category: 'Perfuração', daily: 890, total: 2, available: 1, type: 'drill', detail: 'Perfuração precisa para aplicações industriais com operação estável e segura.', specs: [['Potência', '80 kW'], ['Profundidade', 'Até 18 m'], ['Aplicação', 'Industrial']] }
  ];
  equipment[2].image = 'images/perfuratriz.jpg';
  equipment.push(
    { id: 'exc-210', name: 'Escavadeira hidr\u00E1ulica', brand: 'Wattron Pro', model: 'EX-210', category: 'Terraplanagem', daily: 1180, total: 2, available: 2, type: 'excavator', image: 'images/escavadeira.jpg', detail: 'Escavação e movimentação de solo com precisão para canteiros de obras.', specs: [['Potência', '158 hp'], ['Peso operacional', '21 t'], ['Capacidade da caçamba', '0,9 m³']] },
    { id: 'car-380', name: 'P\u00E1 carregadeira', brand: 'Wattron Move', model: 'WA-380', category: 'Movimentação de cargas', daily: 680, total: 3, available: 2, type: 'forklift', image: 'images/carregadeira.jpg', detail: 'Pá carregadeira para movimentação de materiais em operações industriais.', specs: [['Capacidade', '3.000 kg'], ['Potência', '180 hp'], ['Aplicação', 'Movimentação']] },
    { id: 'prs-60', name: 'Prensa hidr\u00E1ulica', brand: 'Wattron Force', model: 'PH-60', category: 'Prensagem', daily: 540, total: 2, available: 2, type: 'drill', image: 'images/prensa.jpg', detail: 'Equipamento demonstrativo para conformação e operações de prensagem.', specs: [['Força nominal', '200 t'], ['Curso', '500 mm'], ['Comando', 'Bimanual']] }
  );
  equipment.push(
    { id: 'rt-90', name: 'Retroescavadeira', brand: 'Wattron Pro', model: 'RT-90', category: 'Terraplanagem', daily: 780, total: 3, available: 2, type: 'excavator', detail: 'Braço traseiro e concha frontal para abertura de valas, carregamento e serviços urbanos.', specs: [['Tração', '4x4'], ['Caçamba', '1,0 m³'], ['Escavação', '4,2 m']] },
    { id: 'ec-30', name: 'Empilhadeira a combustão', brand: 'Wattron Move', model: 'EC-30', category: 'Movimentação de cargas', daily: 390, total: 4, available: 3, type: 'forklift', detail: 'Empilhadeira contrabalançada para carga e descarga em pátios e docas.', specs: [['Carga', '3,0 t'], ['Elevação', '4,0 m'], ['Combustível', 'GLP']] },
    { id: 'pe-12', name: 'Plataforma elevatória', brand: 'Wattron Move', model: 'PE-12', category: 'Movimentação de cargas', daily: 540, total: 2, available: 1, type: 'forklift', detail: 'Plataforma articulada para manutenção e instalação em altura.', specs: [['Altura', '12 m'], ['Alcance', '6,5 m'], ['Tipo', 'Articulada']] },
    { id: 'tp-20', name: 'Transpaleteira elétrica', brand: 'Wattron Move', model: 'TP-20', category: 'Movimentação de cargas', daily: 185, total: 5, available: 4, type: 'forklift', detail: 'Deslocamento de paletes em corredores e centros de distribuição.', specs: [['Carga', '2,0 t'], ['Bateria', '24 V'], ['Largura', '680 mm']] },
    { id: 'md-45', name: 'Martelete demolidor', brand: 'Wattron Drill', model: 'MD-45', category: 'Perfuração', daily: 145, total: 6, available: 5, type: 'drill', detail: 'Demolição localizada de concreto e alvenaria em reformas.', specs: [['Impacto', '45 J'], ['Potência', '1.700 W'], ['Tensão', '220 V']] },
    { id: 'ps-52', name: 'Perfurador de solo', brand: 'Wattron Drill', model: 'PS-52', category: 'Perfuração', daily: 95, total: 4, available: 3, type: 'drill', detail: 'Perfuração para postes, cercas e fundações leves.', specs: [['Motor', '52 cc'], ['Broca', '300 mm'], ['Partida', 'Manual']] },
    { id: 'gd-75', name: 'Gerador a diesel', brand: 'Wattron Power', model: 'GD-75', category: 'Geração de energia', daily: 460, total: 3, available: 2, type: 'machine', detail: 'Energia temporária para ferramentas e estruturas de obra.', specs: [['Potência', '75 kVA'], ['Tanque', '180 L'], ['Tensão', '220/380 V']] },
    { id: 'gp-08', name: 'Gerador portátil', brand: 'Wattron Power', model: 'GP-08', category: 'Geração de energia', daily: 110, total: 5, available: 4, type: 'machine', detail: 'Fonte compacta de apoio para cargas leves e operações de campo.', specs: [['Potência', '8 kVA'], ['Tanque', '15 L'], ['Tensão', '220 V']] },
    { id: 'ci-30', name: 'Compressor industrial', brand: 'Wattron Air', model: 'CI-30', category: 'Equipamentos industriais', daily: 220, total: 5, available: 4, type: 'machine', detail: 'Ar comprimido para linhas pneumáticas e ferramentas de manutenção.', specs: [['Vazão', '30 m³/min'], ['Pressão', '8 bar'], ['Tanque', '500 L']] },
    { id: 'ms-350', name: 'Máquina de solda', brand: 'Wattron Force', model: 'MS-350', category: 'Equipamentos industriais', daily: 130, total: 4, available: 3, type: 'machine', detail: 'Fonte inversora trifásica para trabalhos de soldagem industrial.', specs: [['Corrente', '350 A'], ['Ciclo', '60%'], ['Alimentação', 'Trifásica']] },
    { id: 'rc-12', name: 'Rolo compactador', brand: 'Wattron Road', model: 'RC-12', category: 'Compactação', daily: 620, total: 2, available: 1, type: 'machine', detail: 'Rolo tandem vibratório para base, estacionamentos e acessos.', specs: [['Largura', '1.200 mm'], ['Peso', '1,2 t'], ['Vibração', 'Dupla frequência']] },
    { id: 'pv-90', name: 'Placa vibratória', brand: 'Wattron Road', model: 'PV-90', category: 'Compactação', daily: 160, total: 5, available: 4, type: 'machine', detail: 'Compactação reversível de valas, calçadas e áreas confinadas.', specs: [['Força', '90 kN'], ['Peso', '90 kg'], ['Base', 'Reversível']] }
  );
  const imageById = {
    'trt-65':'trator-esteiras.jpg','emp-25':'empilhadeira-eletrica.jpg','per-80':'perfuratriz-industrial.jpg',
    'exc-210':'escavadeira-hidraulica.jpg','car-380':'pa-carregadeira.jpg','prs-60':'prensa-hidraulica.jpg',
    'rt-90':'retroescavadeira.jpg','ec-30':'empilhadeira-combustao.jpg','pe-12':'plataforma-elevatoria.jpg',
    'tp-20':'transpaleteira-eletrica.jpg','md-45':'martelete-demolidor.jpg','ps-52':'perfurador-de-solo.jpg',
    'gd-75':'gerador-diesel.jpg','gp-08':'gerador-portatil.jpg','ci-30':'compressor-industrial.jpg',
    'ms-350':'maquina-de-solda.jpg','rc-12':'rolo-compactador.jpg','pv-90':'placa-vibratoria.jpg'
  };
  equipment.forEach(item => { item.image = `images/equipamentos/${imageById[item.id]}`; });
  const initialState = {
    quotes: [
      { id: 'ORC-DEMO-031', equipmentId: 'emp-25', quantity: 1, start: '2026-12-21', end: '2026-12-23', days: 3, delivery: false, distance: 0, total: 1290, status: 'Aguardando análise' },
      { id: 'ORC-DEMO-028', equipmentId: 'per-80', quantity: 1, start: '2026-12-12', end: '2026-12-13', days: 2, delivery: true, distance: 8, total: 1834, status: 'Aprovado' }
    ],
    rentals: [
      { id: 'LOC-DEMO-014', equipmentId: 'exc-210', quantity: 1, start: '2026-12-14', end: '2026-12-20', status: 'Em andamento', returnRequested: false, maintenance: false },
      { id: 'LOC-DEMO-011', equipmentId: 'car-380', quantity: 1, start: '2026-12-10', end: '2026-12-22', status: 'Em andamento', returnRequested: false, maintenance: false }
    ],
    maintenance: [{ id: 'MAN-DEMO-004', equipmentId: 'per-80', quantity: 1, status: 'Em andamento' }],
    history: [{ id: 'LOC-DEMO-009', title: 'Empilhadeira elétrica · EM-25', date: 'Novembro de 2026', status: 'Encerrada' }]
  };
  const state = loadState();
  const el = (selector) => document.querySelector(selector);
  const escapeHtml = (value) => String(value).replace(/[&<>"']/g, (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[char]));
  const datePt = (value) => value ? new Intl.DateTimeFormat('pt-BR').format(new Date(`${value}T12:00:00`)) : '—';
  const byId = (id) => equipment.find((item) => item.id === id) || equipment[0];
  function loadState() {
    try {
      const saved = JSON.parse(localStorage.getItem(STORAGE_KEY));
      if (saved && Array.isArray(saved.quotes) && Array.isArray(saved.rentals) && Array.isArray(saved.history) && Array.isArray(saved.maintenance)) return saved;
    } catch (_) { /* Dados ausentes ou inválidos: usa a demonstração inicial. */ }
    return structuredClone(initialState);
  }
  function saveState() { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); }
  function notify(message) {
    const toast = el('#toast');
    toast.textContent = message;
    toast.classList.add('show');
    window.clearTimeout(notify.timer);
    notify.timer = window.setTimeout(() => toast.classList.remove('show'), 3200);
  }
  function art(type) {
    return `<div class="equipment-art ${type}" aria-hidden="true"><i class="boom"></i><i class="bucket"></i><i class="wheel"></i></div>`;
  }
  function cardMarkup(item) {
    const available = item.available > 0;
    return `<article class="equipment-card"><div class="equipment-visual">${item.image ? `<img class="equipment-photo" src="${item.image}" alt="${escapeHtml(item.name)}" loading="lazy">` : art(item.type)}<span class="availability-badge ${available ? '' : 'busy'}">${available ? `${item.available} disponíveis` : 'Indisponível'}</span></div><div class="equipment-copy"><span class="equipment-meta">${escapeHtml(item.category)}</span><h3>${escapeHtml(item.name)}</h3><p class="equipment-model">${escapeHtml(item.brand)} · ${escapeHtml(item.model)}</p><div class="equipment-bottom"><div class="equipment-price"><b>${money.format(item.daily)}</b><span>por diária</span></div><div class="card-actions"><button class="button button-outline details-button" data-detail="${item.id}" type="button">Detalhes</button><button class="button button-yellow select-button" data-select="${item.id}" type="button" ${available ? '' : 'disabled'}>Cotar</button></div></div></div></article>`;
  }
  function categories() {
    const select = el('#category-filter');
    [...new Set(equipment.map((item) => item.category))].sort().forEach((category) => {
      const option = document.createElement('option'); option.value = category; option.textContent = category; select.append(option);
    });
    el('#quote-equipment').innerHTML = equipment.map((item) => `<option value="${item.id}">${escapeHtml(item.name)} · ${escapeHtml(item.model)} — ${money.format(item.daily)}/dia</option>`).join('');
  }
  function renderCatalog() {
    const search = el('#search').value.trim().toLocaleLowerCase('pt-BR');
    const category = el('#category-filter').value;
    const filtered = equipment.filter((item) => `${item.name} ${item.brand} ${item.model} ${item.category}`.toLocaleLowerCase('pt-BR').includes(search) && (!category || category === item.category));
    const sort = el('#sort-order').value;
    if (sort === 'price-asc') filtered.sort((a, b) => a.daily - b.daily);
    if (sort === 'price-desc') filtered.sort((a, b) => b.daily - a.daily);
    if (sort === 'name') filtered.sort((a, b) => a.name.localeCompare(b.name, 'pt-BR'));
    el('#equipment-grid').innerHTML = filtered.map(cardMarkup).join('');
    el('#catalog-count').textContent = `${String(filtered.length).padStart(2, '0')} ${filtered.length === 1 ? 'EQUIPAMENTO' : 'EQUIPAMENTOS'}`;
    el('#empty-state').hidden = filtered.length > 0;
    el('#equipment-grid').hidden = filtered.length === 0;
    el('#equipment-grid').querySelectorAll('[data-select]').forEach((button) => button.addEventListener('click', () => chooseEquipment(button.dataset.select)));
    el('#equipment-grid').querySelectorAll('[data-detail]').forEach((button) => button.addEventListener('click', () => showDetails(button.dataset.detail)));
  }
  function chooseEquipment(id) {
    el('#quote-equipment').value = id;
    el('#simulador').scrollIntoView({ behavior: 'smooth' });
    notify(`${byId(id).name} selecionado para a simulação.`);
  }
  function showDetails(id) {
    const item = byId(id);
    el('#dialog-content').innerHTML = `<div class="dialog-body"><div class="equipment-visual">${item.image ? `<img class="equipment-photo" src="${item.image}" alt="${escapeHtml(item.name)}">` : art(item.type)}</div><span class="equipment-meta">${escapeHtml(item.category)}</span><h2 id="dialog-title">${escapeHtml(item.name)}</h2><p>${escapeHtml(item.detail)}</p><div class="dialog-facts">${item.specs.map(([label, value]) => `<div><small>${escapeHtml(label)}</small><b>${escapeHtml(value)}</b></div>`).join('')}<div><small>Diária demonstrativa</small><b>${money.format(item.daily)}</b></div></div><button class="button button-yellow" data-dialog-select="${item.id}" type="button">Simular este equipamento →</button></div>`;
    el('#dialog-content').querySelector('[data-dialog-select]').addEventListener('click', () => { el('#equipment-dialog').close(); chooseEquipment(id); });
    el('#equipment-dialog').showModal();
  }
  function renderClient() {
    const pendingQuotes = state.quotes.filter((quote) => ['Aguardando análise', 'Pendente'].includes(quote.status));
    const activeRentals = state.rentals.filter((rental) => !['Encerrada', 'Cancelada'].includes(rental.status));
    const nextRental = [...activeRentals].sort((a, b) => a.end.localeCompare(b.end))[0];
    el('#client-open-count').textContent = pendingQuotes.length;
    el('#client-active-count').textContent = activeRentals.length;
    el('#client-next-return').textContent = nextRental ? datePt(nextRental.end) : '—';
    el('#quote-list').innerHTML = state.quotes.length ? state.quotes.map((quote) => `<div class="record-row"><div><b>${escapeHtml(quote.id)} · ${escapeHtml(byId(quote.equipmentId).name)}</b><small>${quote.days} diárias · ${datePt(quote.start)} a ${datePt(quote.end)} · ${quote.delivery ? 'Entrega' : 'Retirada'}</small></div><span class="status-chip ${quote.status === 'Aprovado' ? 'success' : 'pending'}">${escapeHtml(quote.status)}</span><span class="record-total">${money.format(quote.total)}</span></div>`).join('') : '<p class="empty-row">Nenhum orçamento nesta demonstração. Use o simulador para criar um.</p>';
    el('#rental-list').innerHTML = activeRentals.length ? activeRentals.map((rental) => {
      const item = byId(rental.equipmentId);
      const status = rental.returnRequested ? 'Devolução solicitada' : rental.status;
      const action = rental.returnRequested ? `<span class="status-chip pending">Aguardando confirmação</span>` : `<button class="row-action" data-return="${rental.id}" type="button">Solicitar devolução</button>`;
      return `<div class="record-row"><div><b>${escapeHtml(rental.id)} · ${escapeHtml(item.name)}</b><small>Prevista para ${datePt(rental.end)} · Quantidade ${rental.quantity}</small></div><span class="status-chip ${rental.returnRequested ? 'pending' : ''}">${escapeHtml(status)}</span>${action}</div>`;
    }).join('') : '<p class="empty-row">Sem locações ativas no momento.</p>';
    el('#rental-list').querySelectorAll('[data-return]').forEach((button) => button.addEventListener('click', () => requestReturn(button.dataset.return)));
    el('#history-list').innerHTML = state.history.length ? state.history.map((record) => `<div class="record-row"><div><b>${escapeHtml(record.id)} · ${escapeHtml(record.title)}</b><small>${escapeHtml(record.date)}</small></div><span class="status-chip success">${escapeHtml(record.status)}</span><span></span></div>`).join('') : '<p class="empty-row">O histórico de locações encerradas aparecerá aqui.</p>';
  }
  function requestReturn(id) {
    const rental = state.rentals.find((item) => item.id === id);
    if (!rental || rental.returnRequested || rental.status === 'Encerrada') return;
    if (!window.confirm('Simular o envio da solicitação de devolução para a equipe?')) return;
    rental.returnRequested = true;
    saveState(); renderAll(); notify('Solicitação de devolução enviada para a fila administrativa demonstrativa.');
  }
  function confirmReturn(id, maintenance) {
    const rental = state.rentals.find((item) => item.id === id);
    if (!rental || !rental.returnRequested) return;
    const item = byId(rental.equipmentId);
    rental.status = 'Encerrada';
    rental.returnRequested = false;
    rental.maintenance = maintenance;
    if (maintenance) state.maintenance.unshift({ id: `MAN-DEMO-${String(Date.now()).slice(-5)}`, equipmentId: item.id, quantity: rental.quantity, status: 'Em andamento' });
    else item.available = Math.min(item.total, item.available + rental.quantity);
    state.history.unshift({ id: rental.id, title: `${item.name} · ${item.model}`, date: `Devolvido em ${new Intl.DateTimeFormat('pt-BR').format(new Date())}`, status: maintenance ? 'Encaminhado para manutenção' : 'Encerrada' });
    saveState(); renderAll(); notify(maintenance ? 'Recebimento registrado; equipamento encaminhado à manutenção.' : 'Recebimento confirmado e disponibilidade atualizada.');
  }
  function renderAdmin() {
    const active = state.rentals.filter((rental) => !['Encerrada', 'Cancelada'].includes(rental.status));
    const returns = active.filter((rental) => rental.returnRequested);
    const pending = state.quotes.filter((quote) => ['Aguardando análise', 'Pendente'].includes(quote.status));
    const maintenanceUnits = state.maintenance.filter((record) => record.status !== 'Concluída').reduce((sum, record) => sum + record.quantity, 0);
    el('#metric-equipment').textContent = equipment.reduce((sum, item) => sum + item.total, 0);
    el('#metric-rentals').textContent = active.reduce((sum, rental) => sum + rental.quantity, 0);
    el('#metric-returns').textContent = returns.length;
    el('#metric-quotes').textContent = pending.length;
    el('#admin-return-list').innerHTML = returns.map((rental) => `<tr><td>${escapeHtml(rental.id)}</td><td>${escapeHtml(byId(rental.equipmentId).name)}</td><td><span class="status-chip pending">Aguardando recebimento</span></td><td><button class="row-action" data-confirm="${rental.id}" type="button">Confirmar devolução</button> <button class="row-action" data-maintenance="${rental.id}" type="button">Enviar à manutenção</button></td></tr>`).join('');
    el('#admin-empty').hidden = returns.length > 0;
    el('#admin-return-list').querySelectorAll('[data-confirm]').forEach((button) => button.addEventListener('click', () => confirmReturn(button.dataset.confirm, false)));
    el('#admin-return-list').querySelectorAll('[data-maintenance]').forEach((button) => button.addEventListener('click', () => confirmReturn(button.dataset.maintenance, true)));
    const openMaintenance = state.maintenance.filter((record) => record.status !== 'Concluída');
    el('#admin-maintenance-list').innerHTML = openMaintenance.map((record) => `<tr><td>${escapeHtml(record.id)}</td><td>${escapeHtml(byId(record.equipmentId).name)}</td><td>${record.quantity}</td><td><span class="status-chip pending">${escapeHtml(record.status)}</span></td><td><button class="row-action" data-complete-maintenance="${record.id}" type="button">Concluir manutenção</button></td></tr>`).join('');
    el('#maintenance-empty').hidden = openMaintenance.length > 0;
    el('#admin-maintenance-list').querySelectorAll('[data-complete-maintenance]').forEach((button) => button.addEventListener('click', () => completeMaintenance(button.dataset.completeMaintenance)));
    renderCharts(maintenanceUnits, active.reduce((sum, rental) => sum + rental.quantity, 0));
  }
  function completeMaintenance(id) {
    const record = state.maintenance.find((item) => item.id === id && item.status !== 'Concluída');
    if (!record) return;
    record.status = 'Concluída';
    const item = byId(record.equipmentId);
    item.available = Math.min(item.total, item.available + record.quantity);
    saveState(); renderAll(); notify('Manutenção concluída; disponibilidade demonstrativa atualizada.');
  }
  function renderCharts(maintenanceUnits, rentedUnits) {
    const values = [42, 58, 47, 72, 63, 86];
    const labels = ['Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez'];
    el('#revenue-chart').innerHTML = values.map((value, index) => `<div class="bar-item"><span style="height:${value}%" data-value="${money.format(value * 1000)}" title="${money.format(value * 1000)}"></span><small>${labels[index]}</small></div>`).join('');
    const total = equipment.reduce((sum, item) => sum + item.total, 0);
    const rented = rentedUnits;
    const available = Math.max(0, total - rented - maintenanceUnits);
    const pAvailable = total ? available / total * 100 : 0;
    const pRented = total ? rented / total * 100 : 0;
    el('#equipment-donut').style.background = `conic-gradient(#2f87ad 0 ${pAvailable}%,#e4ad26 ${pAvailable}% ${pAvailable + pRented}%,#80909a ${pAvailable + pRented}% 100%)`;
    el('#donut-total').textContent = total;
    el('#equipment-legend').innerHTML = `<div><i></i>${available} disponíveis</div><div><i></i>${rented} alugados</div><div><i></i>${maintenanceUnits} em manutenção</div>`;
    el('#equipment-donut').setAttribute('aria-label', `Distribuição: ${available} disponíveis, ${rented} alugados, ${maintenanceUnits} em manutenção`);
  }
  function renderAll() { renderCatalog(); renderClient(); renderAdmin(); }
  function calculateQuote(event) {
    event.preventDefault();
    const item = byId(el('#quote-equipment').value);
    const quantity = Number(el('#quote-quantity').value);
    const start = el('#quote-start').value;
    const end = el('#quote-end').value;
    const delivery = document.querySelector('input[name="delivery-mode"]:checked').value === 'delivery';
    const distance = delivery ? Number(el('#quote-distance').value) : 0;
    const result = el('#quote-result');
    const error = (message) => { result.hidden = false; result.innerHTML = `<p class="validation-error" role="alert">${escapeHtml(message)}</p>`; };
    if (!Number.isInteger(quantity) || quantity < 1) return error('Informe uma quantidade inteira maior que zero.');
    if (quantity > item.available) return error(`Há ${item.available} unidade(s) disponível(is) para esta simulação.`);
    if (!start || !end) return error('Informe as datas inicial e final do período.');
    const startDate = new Date(`${start}T12:00:00`), endDate = new Date(`${end}T12:00:00`);
    if (Number.isNaN(startDate.getTime()) || Number.isNaN(endDate.getTime()) || endDate < startDate) return error('O período informado é inválido. A data final deve ser igual ou posterior à inicial.');
    if (delivery && (el('#quote-distance').value.trim() === '' || !Number.isFinite(distance) || distance < 0)) return error('A distância de entrega deve ser um número igual ou maior que zero.');
    const days = Math.floor((endDate - startDate) / 86400000) + 1;
    if (!Number.isInteger(days) || days < 1) return error('O período deve conter pelo menos uma diária.');
    const subtotal = item.daily * quantity * days;
    const freight = Math.round(distance * FREIGHT_PER_KM * 100) / 100;
    const total = subtotal + freight;
    result.hidden = false;
    result.innerHTML = `<h3>Estimativa da proposta</h3><div class="quote-lines"><span>${escapeHtml(item.name)} · ${quantity} un. × ${days} diária(s)</span><span>${money.format(subtotal)}</span><span>${delivery ? `Entrega estimada · ${distance.toLocaleString('pt-BR')} km` : 'Retirada presencial'}</span><span>${money.format(freight)}</span></div><div class="quote-lines quote-total"><strong>Total estimado</strong><strong>${money.format(total)}</strong></div><button class="button button-yellow" id="save-quote" type="button">Salvar orçamento demonstrativo →</button>`;
    el('#save-quote').addEventListener('click', () => {
      const quote = { id: `ORC-DEMO-${String(Date.now()).slice(-5)}`, equipmentId: item.id, quantity, start, end, days, delivery, distance, total, status: 'Aguardando análise' };
      state.quotes.unshift(quote); saveState(); renderAll();
      result.innerHTML = `<h3>Orçamento salvo nesta demonstração</h3><div class="quote-lines"><span>Identificador</span><strong>${escapeHtml(quote.id)}</strong><span>Total estimado</span><strong>${money.format(total)}</strong></div><p class="quote-confirmation">A solicitação fictícia agora aparece no portal do cliente e na fila administrativa.</p>`;
      notify('Orçamento demonstrativo salvo.');
    });
  }
  function init() {
    categories();
    const today = new Date();
    const asDate = (date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    const end = new Date(today); end.setDate(today.getDate() + 2);
    el('#quote-start').value = asDate(today); el('#quote-end').value = asDate(end);
    el('#availability-start').value = asDate(today); el('#availability-end').value = asDate(end);
    el('#search').addEventListener('input', renderCatalog);
    el('#category-filter').addEventListener('change', renderCatalog);
    el('#sort-order').addEventListener('change', renderCatalog);
    el('#clear-filters').addEventListener('click', clearFilters);
    el('#empty-clear').addEventListener('click', clearFilters);
    el('#check-availability').addEventListener('click', () => {
      const startValue = el('#availability-start').value, endValue = el('#availability-end').value;
      if (!startValue || !endValue || endValue < startValue) { el('#catalog-status').textContent = 'Informe um período válido para consultar.'; return; }
      el('#catalog-status').textContent = `Disponibilidade demonstrativa consultada para ${datePt(startValue)} a ${datePt(endValue)}. As quantidades exibidas são exemplos.`;
    });
    el('#quote-form').addEventListener('submit', calculateQuote);
    document.querySelectorAll('input[name="delivery-mode"]').forEach((radio) => radio.addEventListener('change', () => { el('#distance-field').hidden = radio.value !== 'delivery' || !radio.checked; }));
    el('#reset-demo').addEventListener('click', () => {
      if (!window.confirm('Restaurar os dados fictícios iniciais desta demonstração?')) return;
      localStorage.removeItem(STORAGE_KEY); window.location.reload();
    });
    el('.dialog-close').addEventListener('click', () => el('#equipment-dialog').close());
    el('#equipment-dialog').addEventListener('click', (event) => { if (event.target === el('#equipment-dialog')) el('#equipment-dialog').close(); });
    const menuToggle = el('.menu-toggle');
    menuToggle.addEventListener('click', () => { const nav = el('#main-nav'); const open = nav.classList.toggle('open'); menuToggle.setAttribute('aria-expanded', String(open)); });
    el('#main-nav').querySelectorAll('a').forEach((link) => link.addEventListener('click', () => { el('#main-nav').classList.remove('open'); menuToggle.setAttribute('aria-expanded', 'false'); }));
    renderAll();
  }
  function clearFilters() {
    el('#search').value = ''; el('#category-filter').value = ''; el('#sort-order').value = 'featured'; el('#catalog-status').textContent = '';
    renderCatalog();
  }
  init();
})();
