import { LitElement, html, css } from 'https://unpkg.com/lit@2.8.0/index.js?module';

const OP_LABELS = {
  ITEM_IS: 'Item is',
  ITEM_IS_NOT: 'Item is not',
  PRICE_EQ: 'Price is equal to',
  PRICE_GTE: 'Price is greater than or equal to',
  PRICE_GT: 'Price is greater than',
  PRICE_LTE: 'Price is less than or equal to',
  PRICE_LT: 'Price is less than',
};

const ITEM_VALUES = ['gold', 'silver', 'platinum'];

function emptyTemplate() {
  return { id: null, title: '', content: '', recipients: [], rules: [] };
}

export class AppRoot extends LitElement {
  static styles = css`
    .layout { display:flex; height:100%; }
    .list { width: 320px; border-right: 1px solid #ddd; padding: 12px; box-sizing: border-box; overflow:auto; }
    .details { flex: 1; padding: 16px; box-sizing: border-box; overflow:auto; }
    button { padding: 6px 10px; cursor: pointer; }
    .item { padding: 10px; border-radius: 10px; margin: 6px 0; cursor:pointer; border:1px solid transparent; }
    .item:hover { background:#f6f6f6; }
    .item.sel { border-color:#ddd; background:#fafafa; }
    .row { display:flex; gap:8px; align-items:center; }
    input, textarea, select { width: 100%; padding: 8px; box-sizing:border-box; border:1px solid #ccc; border-radius: 10px; }
    textarea { min-height: 120px; resize: vertical; }
    h2 { margin: 0 0 12px; font-size: 18px; }
    h3 { margin: 18px 0 8px; font-size: 14px; }
    .pillrow { display:flex; gap:8px; flex-wrap:wrap; margin-top:8px; }
    .pill { display:flex; align-items:center; gap:8px; border:1px solid #ddd; padding:6px 10px; border-radius: 999px; }
    .grid { display:grid; grid-template-columns: 1fr 220px 1fr 120px; gap: 8px; align-items:center; }
    .actions { display:flex; gap:8px; justify-content:flex-end; margin-top:16px; }
    .danger { border-color:#ffb3b3; background:#fff5f5; }
  `;

  static properties = {
    templates: { state: true },
    selectedId: { state: true },
    editing: { state: true },
    status: { state: true },
    error: { state: true }
  };

  constructor() {
    super();
    this.templates = [];
    this.selectedId = null;
    this.editing = emptyTemplate();
    this.status = '';
    this.error = '';
  }

  connectedCallback() {
    super.connectedCallback();
    this.load();
  }

  async load() {
    this.status = 'Ładowanie...';
    this.error = '';
    try {
      const res = await fetch('/api/templates');
      this.templates = await res.json();
      if (this.selectedId) {
        const found = this.templates.find(t => t.id === this.selectedId);
        if (found) this.editing = structuredClone(found);
      }
    } catch (e) {
      this.error = 'Nie udało się pobrać listy szablonów.';
    } finally {
      this.status = '';
    }
  }

  select(t) {
    this.selectedId = t?.id ?? null;
    this.editing = structuredClone(t ?? emptyTemplate());
    this.error = '';
  }

  newTemplate() {
    this.select(emptyTemplate());
  }

  updateField(field, value) {
    this.editing = { ...this.editing, [field]: value };
  }

  addRecipient(email) {
    const e = (email || '').trim();
    if (!e) return;
    const recipients = [...(this.editing.recipients ?? [])];
    if (!recipients.includes(e)) recipients.push(e);
    this.editing = { ...this.editing, recipients };
  }

  removeRecipient(email) {
    const recipients = (this.editing.recipients ?? []).filter(r => r !== email);
    this.editing = { ...this.editing, recipients };
  }

  addRule() {
    const rules = [...(this.editing.rules ?? [])];
    rules.push({ id: null, operator: 'ITEM_IS', operand: 'gold' });
    this.editing = { ...this.editing, rules };
  }

  updateRule(idx, patch) {
    const rules = [...(this.editing.rules ?? [])];
    rules[idx] = { ...rules[idx], ...patch };

    const op = rules[idx].operator;
    if (op === 'ITEM_IS' || op === 'ITEM_IS_NOT') {
      if (!ITEM_VALUES.includes((rules[idx].operand || '').toLowerCase())) {
        rules[idx].operand = 'gold';
      }
    } else {
      if (ITEM_VALUES.includes((rules[idx].operand || '').toLowerCase())) {
        rules[idx].operand = '0.00';
      }
    }

    this.editing = { ...this.editing, rules };
  }

  removeRule(idx) {
    const rules = [...(this.editing.rules ?? [])];
    rules.splice(idx, 1);
    this.editing = { ...this.editing, rules };
  }

  validateLocal(t) {
    const errs = [];
    if (!t.title?.trim()) errs.push('Tytuł jest wymagany.');
    if (!t.content?.trim()) errs.push('Treść jest wymagana.');
    if (!Array.isArray(t.recipients) || t.recipients.length === 0) errs.push('Dodaj co najmniej jednego odbiorcę.');
    if (!Array.isArray(t.rules)) errs.push('Reguły muszą być listą (może być pusta).');

    for (const r of (t.rules ?? [])) {
      const op = r.operator;
      const operand = (r.operand ?? '').trim();
      if (!operand) errs.push('Operand reguły nie może być pusty.');
      if (op && op.startsWith('PRICE_')) {
        if (!/^\d+(\.\d{2})$/.test(operand)) errs.push('Operand price musi mieć format liczby z 2 miejscami po przecinku (np. 123.45).');
      } else if (op === 'ITEM_IS' || op === 'ITEM_IS_NOT') {
        if (!ITEM_VALUES.includes(operand.toLowerCase())) errs.push('Operand dla Item musi być: gold/silver/platinum.');
      }
    }
    return errs;
  }

  async save() {
    this.error = '';
    const errs = this.validateLocal(this.editing);
    if (errs.length) {
      this.error = errs.join(' ');
      return;
    }

    this.status = 'Zapisywanie...';
    try {
      const isUpdate = !!this.editing.id;
      const method = isUpdate ? 'PUT' : 'POST';
      const url = isUpdate ? `/api/templates/${this.editing.id}` : '/api/templates';
      
      const res = await fetch(url, {
        method: method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(this.editing)
      });

      if (!res.ok) {
        const pd = await res.json().catch(() => ({}));
        throw new Error(pd?.detail || 'Błąd zapisu');
      }

      const saved = await res.json();
      await this.load();
      this.select(saved);
    } catch (e) {
      this.error = e.message || 'Nie udało się zapisać.';
    } finally {
      this.status = '';
    }
  }

  async del() {
    if (!this.editing?.id) {
      this.select(emptyTemplate());
      return;
    }
    this.status = 'Usuwanie...';
    this.error = '';
    try {
      const res = await fetch(`/api/templates/${this.editing.id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Błąd usuwania');
      this.selectedId = null;
      this.editing = emptyTemplate();
      await this.load();
    } catch (e) {
      this.error = e.message || 'Nie udało się usunąć.';
    } finally {
      this.status = '';
    }
  }

  renderRule(r, idx) {
    const isItemOp = r.operator === 'ITEM_IS' || r.operator === 'ITEM_IS_NOT';

    return html`
      <div class="grid">
        <div>${idx + 1}.</div>
        <select
            @change=${e => this.updateRule(idx, { operator: e.target.value })}
        >
          ${Object.keys(OP_LABELS).map(k => html`
          <option value=${k} ?selected=${k === r.operator}>
            ${OP_LABELS[k]}
          </option>
        `)}
        </select>

        ${isItemOp ? html`
          <select .value=${(r.operand).toLowerCase()}
                  @change=${e => this.updateRule(idx, { operand: e.target.value })}>
            ${ITEM_VALUES.map(v => html`<option value=${v}>${v}</option>`)}
          </select>
        ` : html`
          <input placeholder="np. 123.45"
                 .value=${r.operand ?? ''}
                 @input=${e => this.updateRule(idx, { operand: e.target.value })} />
        `}

        <button class="danger" @click=${() => this.removeRule(idx)}>Usuń</button>
      </div>
    `;
  }

  render() {
    const selId = this.selectedId;
    return html`
      <div class="layout">
        <div class="list">
          <div class="row" style="justify-content:space-between; margin-bottom:10px;">
            <strong>Szablony</strong>
            <button @click=${this.newTemplate}>Dodaj</button>
          </div>

          ${this.templates.map(t => html`
            <div class="item ${t.id === selId ? 'sel' : ''}" @click=${() => this.select(t)}>
              <div style="font-weight:600">${t.title}</div>
            </div>
          `)}

          ${this.status ? html`<p class="hint">${this.status}</p>` : ''}
        </div>

        <div class="details">
          <h2>Edycja</h2>

          ${this.error ? html`<p class="danger" style="padding:10px;border-radius:12px;">${this.error}</p>` : ''}

          <h3>Tytuł</h3>
          <input .value=${this.editing.title ?? ''}
                 @input=${e => this.updateField('title', e.target.value)} />

          <h3>Treść</h3>
          <textarea .value=${this.editing.content ?? ''}
                    @input=${e => this.updateField('content', e.target.value)}></textarea>

          <h3>Odbiorcy</h3>
          <div class="row">
            <input id="rec" placeholder="email@domain.com" />
            <button @click=${() => {
              const el = this.renderRoot.querySelector('#rec');
              this.addRecipient(el.value);
              el.value = '';
            }}>Dodaj</button>
          </div>

          <div class="pillrow">
            ${(this.editing.recipients ?? []).map(r => html`
              <span class="pill">
                <span>${r}</span>
                <button @click=${() => this.removeRecipient(r)}>Usuń</button>
              </span>
            `)}
          </div>

          <h3>Reguły wysyłki</h3>
          ${(this.editing.rules ?? []).map((r, idx) => this.renderRule(r, idx))}
          <div class="row" style="margin-top:10px;">
            <button @click=${this.addRule}>Dodaj regułę</button>
          </div>

          <div class="actions">
            <button class="danger" @click=${this.del}>Usuń</button>
            <button @click=${this.save}>Zapisz</button>
          </div>
        </div>
      </div>
    `;
  }
}

customElements.define('app-root', AppRoot);