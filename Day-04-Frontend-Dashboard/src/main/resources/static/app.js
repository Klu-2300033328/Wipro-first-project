const API = '/api/students';
const $ = s => document.querySelector(s);
let students = [], editingId = null, deletingId = null;

const palette = ['#ffb454', '#5eead4', '#a5b4ff', '#ff9fb0', '#9be37f', '#7dd3fc'];
const colorFor = s => palette[(s.id || 0) % palette.length];
const esc = t => String(t ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

function toast(msg, isErr) {
  const t = $('#toast');
  t.textContent = msg; t.className = 'toast show' + (isErr ? ' err' : '');
  clearTimeout(toast.t); toast.t = setTimeout(() => t.classList.remove('show'), 2800);
}

async function api(url, opts = {}) {
  const res = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...opts });
  if (res.status === 401) { window.location.href = '/login.html'; throw new Error('Session expired'); }
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw Object.assign(new Error(data.message || 'Something went wrong'), { fields: data.fields });
  return data;
}

async function loadUser() {
  try {
    const u = await api('/api/auth/me');
    const initials = (u.fullName || u.email || 'U').split(/\s+/).slice(0, 2).map(p => p[0]?.toUpperCase() || '').join('');
    $('#userAv').textContent = initials;
    $('#userName').textContent = u.fullName || u.email;
    $('#userPill').hidden = false;
  } catch { /* redirected on 401 */ }
}

async function load() {
  try { students = await api(API); } catch (e) { toast('Could not load students. Is the server running?', true); }
  fillCourses(); render();
}

function fillCourses() {
  const courses = [...new Set(students.map(s => s.course))].sort();
  const cur = $('#courseFilter').value;
  $('#courseFilter').innerHTML = '<option value="">All courses</option>' + courses.map(c => `<option>${esc(c)}</option>`).join('');
  $('#courseFilter').value = courses.includes(cur) ? cur : '';
  $('#courses').innerHTML = courses.map(c => `<option value="${esc(c)}">`).join('');
}

function renderStats() {
  const n = students.length;
  const avg = n ? (students.reduce((a, s) => a + s.gpa, 0) / n).toFixed(2) : '0.00';
  const counts = {}; students.forEach(s => counts[s.course] = (counts[s.course] || 0) + 1);
  const top = Object.entries(counts).sort((a, b) => b[1] - a[1])[0];
  const honours = students.filter(s => s.gpa >= 9).length;
  $('#stats').innerHTML = `
    <div class="stat"><b>${n}</b><span>Students enrolled</span></div>
    <div class="stat"><b>${avg}</b><span>Average GPA</span></div>
    <div class="stat"><b>${honours}</b><span>With GPA 9 or higher</span></div>
    <div class="stat"><b>${Object.keys(counts).length}</b><span>${top ? 'Courses, largest is ' + esc(top[0]) : 'Courses'}</span></div>`;
}

function gpaColor(g) { return g >= 8.5 ? 'var(--mint)' : g >= 7 ? 'var(--amber)' : 'var(--rose)'; }

function render() {
  renderStats();
  const q = $('#search').value.trim().toLowerCase(), course = $('#courseFilter').value, sort = $('#sort').value;
  let list = students.filter(s =>
    (!course || s.course === course) &&
    (!q || [s.firstName, s.lastName, s.email, s.course].some(v => v.toLowerCase().includes(q))));
  list.sort((a, b) => sort === 'firstName' ? a.firstName.localeCompare(b.firstName) : b[sort] - a[sort]);

  $('#empty').hidden = list.length > 0;
  $('#rows').innerHTML = list.map(s => `
    <tr>
      <td><div class="who"><div class="av" style="background:${colorFor(s)}">${esc(s.firstName[0])}${esc(s.lastName[0])}</div>
        <div><strong>${esc(s.firstName)} ${esc(s.lastName)}</strong><small>${esc(s.email)}</small></div></div></td>
      <td>${esc(s.course)}</td>
      <td>Year ${s.yearOfStudy}</td>
      <td><div class="gpa"><span>${s.gpa.toFixed(1)}</span><div class="bar"><i style="width:${s.gpa * 10}%;background:${gpaColor(s.gpa)}"></i></div></div></td>
      <td class="contact">${esc(s.phone) || 'No phone added'}</td>
      <td><div class="row-actions">
        <button class="icon" data-edit="${s.id}">Edit</button>
        <button class="icon del" data-del="${s.id}">Delete</button></div></td>
    </tr>`).join('');
}

/* ---- form ---- */
const form = $('#form');
function clearErrors() { form.querySelectorAll('label').forEach(l => { l.classList.remove('bad'); l.querySelector('small').textContent = ''; }); }
function showErrors(fields = {}) {
  Object.entries(fields).forEach(([name, msg]) => {
    const l = form.elements[name]?.closest('label');
    if (l) { l.classList.add('bad'); l.querySelector('small').textContent = msg; }
  });
}

function openForm(s) {
  editingId = s?.id ?? null; clearErrors(); form.reset();
  $('#formTitle').textContent = s ? 'Edit student' : 'Add student';
  $('#saveBtn').textContent = s ? 'Save changes' : 'Save student';
  if (s) Object.keys(s).forEach(k => form.elements[k] && (form.elements[k].value = s[k] ?? ''));
  $('#formDialog').showModal(); form.elements.firstName.focus();
}

form.addEventListener('submit', async e => {
  e.preventDefault(); clearErrors();
  const body = Object.fromEntries(new FormData(form));
  body.yearOfStudy = +body.yearOfStudy; body.gpa = +body.gpa;
  try {
    await api(editingId ? `${API}/${editingId}` : API, { method: editingId ? 'PUT' : 'POST', body: JSON.stringify(body) });
    $('#formDialog').close();
    toast(editingId ? 'Changes saved' : 'Student added');
    await load();
  } catch (err) {
    if (err.fields) showErrors(err.fields);
    else if (/email/i.test(err.message)) showErrors({ email: err.message });
    else toast(err.message, true);
  }
});

/* ---- events ---- */
$('#addBtn').onclick = () => openForm();
$('#logoutBtn').onclick = async () => {
  try { await fetch('/api/auth/logout', { method: 'POST' }); } finally { window.location.href = '/login.html'; }
};
$('#cancelBtn').onclick = () => $('#formDialog').close();
['#search', '#courseFilter', '#sort'].forEach(id => $(id).addEventListener('input', render));
$('#clearBtn').onclick = () => { $('#search').value = ''; $('#courseFilter').value = ''; render(); };

$('#rows').addEventListener('click', e => {
  const ed = e.target.closest('[data-edit]'), del = e.target.closest('[data-del]');
  if (ed) openForm(students.find(s => s.id == ed.dataset.edit));
  if (del) {
    const s = students.find(x => x.id == del.dataset.del); deletingId = s.id;
    $('#delText').textContent = `${s.firstName} ${s.lastName} will be removed from the student list. This can't be undone.`;
    $('#delDialog').showModal();
  }
});
$('#delCancel').onclick = () => $('#delDialog').close();
$('#delConfirm').onclick = async () => {
  try { await api(`${API}/${deletingId}`, { method: 'DELETE' }); toast('Student deleted'); await load(); }
  catch (e) { toast(e.message, true); }
  $('#delDialog').close();
};
document.querySelectorAll('dialog').forEach(d => d.addEventListener('click', e => { if (e.target === d) d.close(); }));

loadUser();
load();
