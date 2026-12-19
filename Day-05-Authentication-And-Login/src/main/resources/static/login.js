const $ = s => document.querySelector(s);

const tabLogin = $('#tabLogin');
const tabRegister = $('#tabRegister');
const loginForm = $('#loginForm');
const registerForm = $('#registerForm');
const authAlert = $('#authAlert');

function setMode(mode) {
  const isLogin = mode === 'login';
  tabLogin.classList.toggle('active', isLogin);
  tabLogin.setAttribute('aria-selected', String(isLogin));
  tabRegister.classList.toggle('active', !isLogin);
  tabRegister.setAttribute('aria-selected', String(!isLogin));
  loginForm.hidden = !isLogin;
  registerForm.hidden = isLogin;
  clearForm(loginForm);
  clearForm(registerForm);
  hideAlert();
  (isLogin ? loginForm.elements.email : registerForm.elements.fullName).focus();
}

function showAlert(msg) {
  authAlert.textContent = msg;
  authAlert.hidden = false;
}
function hideAlert() {
  authAlert.hidden = true;
  authAlert.textContent = '';
}
function clearForm(form) {
  form.querySelectorAll('label').forEach(l => {
    l.classList.remove('bad');
    l.querySelector('small').textContent = '';
  });
}
function showErrors(form, fields = {}) {
  Object.entries(fields).forEach(([name, msg]) => {
    const l = form.elements[name]?.closest('label');
    if (l) {
      l.classList.add('bad');
      l.querySelector('small').textContent = msg;
    }
  });
}

async function submitAuth(url, form, btn, busyLabel) {
  clearForm(form);
  hideAlert();
  const payload = Object.fromEntries(new FormData(form));
  const originalLabel = btn.textContent;
  btn.disabled = true;
  btn.textContent = busyLabel;

  try {
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
      if (data.fields) showErrors(form, data.fields);
      else showAlert(data.message || 'Could not complete sign in');
      return;
    }
    window.location.href = '/';
  } catch {
    showAlert('Could not reach the server. Please make sure it is running.');
  } finally {
    btn.disabled = false;
    btn.textContent = originalLabel;
  }
}

tabLogin.onclick = () => setMode('login');
tabRegister.onclick = () => setMode('register');

$('#fillDemo').onclick = () => {
  loginForm.elements.email.value = 'admin@campus.edu';
  loginForm.elements.password.value = 'admin123';
  clearForm(loginForm);
  hideAlert();
};

document.querySelectorAll('[data-toggle]').forEach(btn => {
  btn.onclick = () => {
    const input = btn.previousElementSibling;
    const show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    btn.textContent = show ? 'Hide' : 'Show';
    btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
  };
});

loginForm.addEventListener('submit', e => {
  e.preventDefault();
  submitAuth('/api/auth/login', loginForm, $('#loginBtn'), 'Signing in...');
});

registerForm.addEventListener('submit', e => {
  e.preventDefault();
  submitAuth('/api/auth/register', registerForm, $('#registerBtn'), 'Creating account...');
});

