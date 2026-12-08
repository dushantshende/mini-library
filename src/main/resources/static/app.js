const $ = id => document.getElementById(id);
const esc = s => String(s).replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
let auth = sessionStorage.getItem('auth');
let me = null;

async function api(path, method = 'GET', body) {
  const headers = { 'Content-Type': 'application/json' };
  if (auth) headers.Authorization = auth;
  const res = await fetch(path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  const data = await res.json().catch(() => null);
  if (!res.ok) throw new Error((data && data.message) || 'Error ' + res.status);
  return data;
}

function say(id, text, ok = false) {
  const el = $(id);
  el.textContent = text;
  el.className = 'msg' + (ok ? ' ok' : '');
}

async function login() {
  auth = 'Basic ' + btoa($('u').value + ':' + $('p').value);
  try {
    me = await api('/api/auth/me');
    sessionStorage.setItem('auth', auth);
    showApp();
  } catch (e) {
    auth = null;
    say('authMsg', 'Invalid username or password');
  }
}

async function register() {
  auth = null;
  try {
    await api('/api/auth/register', 'POST', { username: $('u').value, password: $('p').value });
    await login();
  } catch (e) { say('authMsg', e.message); }
}

function showApp() {
  $('authView').hidden = true;
  $('appView').hidden = false;
  $('userbox').hidden = false;
  $('who').textContent = me.username + ' (' + me.role + ')';
  $('adminBox').hidden = me.role !== 'ADMIN';
  loadBooks();
  loadIssues();
}

async function loadBooks() {
  try {
    const books = await api('/api/books?q=' + encodeURIComponent($('q').value));
    $('books').innerHTML = books.map(b =>
      `<tr><td>${esc(b.title)}</td><td>${esc(b.author)}</td><td>${b.availableCopies}/${b.totalCopies}</td>
       <td><button data-issue="${b.id}">Issue</button>
       ${me.role === 'ADMIN' ? `<button class="danger" data-del="${b.id}">Delete</button>` : ''}</td></tr>`).join('');
  } catch (e) { say('msg', e.message); }
}

async function loadIssues() {
  try {
    const rows = await api('/api/issues/my');
    $('issues').innerHTML = rows.map(r =>
      `<tr><td>${esc(r.book.title)}</td><td>${r.issueDate}</td>
       <td>${r.returnDate ? r.returnDate : `<button data-ret="${r.id}">Return</button>`}</td></tr>`).join('');
  } catch (e) { say('msg', e.message); }
}

document.addEventListener('click', async e => {
  const d = e.target.dataset;
  try {
    if (d.issue) { await api('/api/issues/' + d.issue, 'POST'); say('msg', 'Book issued', true); }
    else if (d.ret) { await api('/api/issues/' + d.ret + '/return', 'POST'); say('msg', 'Book returned', true); }
    else if (d.del) {
      if (!confirm('Delete this book?')) return;
      await api('/api/books/' + d.del, 'DELETE'); say('msg', 'Book deleted', true);
    } else return;
    loadBooks(); loadIssues();
  } catch (err) { say('msg', err.message); }
});

$('loginBtn').onclick = login;
$('regBtn').onclick = register;
$('q').oninput = loadBooks;
$('logout').onclick = () => { sessionStorage.clear(); location.reload(); };
$('addBtn').onclick = async () => {
  try {
    await api('/api/books', 'POST', { title: $('t').value, author: $('a').value, totalCopies: +$('c').value });
    $('t').value = ''; $('a').value = ''; $('c').value = 1;
    say('msg', 'Book added', true);
    loadBooks();
  } catch (e) { say('msg', e.message); }
};

if (auth) api('/api/auth/me').then(u => { me = u; showApp(); }).catch(() => { auth = null; sessionStorage.clear(); });
