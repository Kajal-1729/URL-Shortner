const form = document.querySelector('#shorten-form');
const message = document.querySelector('#message');
const resultPanel = document.querySelector('#result-panel');
const shortUrl = document.querySelector('#short-url');
const copyResult = document.querySelector('#copy-result');
const linksList = document.querySelector('#links-list');
const refreshLinks = document.querySelector('#refresh-links');

let latestShortUrl = '';

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  setMessage('Creating short URL...');

  const formData = new FormData(form);
  const payload = {
    longUrl: formData.get('longUrl'),
    customAlias: formData.get('customAlias') || null
  };

  try {
    const data = await request('/api/v1/urls', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });

    latestShortUrl = data.shortUrl;
    shortUrl.href = latestShortUrl;
    shortUrl.textContent = latestShortUrl;
    resultPanel.hidden = false;
    form.reset();
    setMessage('Short URL created.');
    await loadLinks();
  } catch (error) {
    setMessage(error.message, true);
  }
});

copyResult.addEventListener('click', async () => {
  if (!latestShortUrl) {
    return;
  }

  await navigator.clipboard.writeText(latestShortUrl);
  setMessage('Copied to clipboard.');
});

refreshLinks.addEventListener('click', loadLinks);

linksList.addEventListener('click', async (event) => {
  const action = event.target.dataset.action;
  const code = event.target.dataset.code;

  if (!action || !code) {
    return;
  }

  if (action === 'copy') {
    await navigator.clipboard.writeText(`${window.location.origin}/${code}`);
    setMessage('Copied to clipboard.');
    return;
  }

  if (action === 'delete') {
    await request(`/api/v1/urls/${code}`, { method: 'DELETE' });
    setMessage('Short URL deleted.');
    await loadLinks();
  }
});

async function loadLinks() {
  try {
    const links = await request('/api/v1/urls');
    renderLinks(links);
  } catch (error) {
    setMessage(error.message, true);
  }
}

function renderLinks(links) {
  if (!links.length) {
    linksList.innerHTML = '<div class="empty">No links yet.</div>';
    return;
  }

  linksList.innerHTML = links.map((link) => {
    const createdAt = formatDate(link.createdAt);
    const lastAccessedAt = link.lastAccessedAt ? formatDate(link.lastAccessedAt) : 'Never';

    return `
      <article class="link-card">
        <a href="/${escapeHtml(link.code)}" target="_blank" rel="noreferrer">${escapeHtml(link.shortUrl)}</a>
        <p class="long-url">${escapeHtml(link.longUrl)}</p>
        <div class="stats">
          <span>${link.clicks} clicks</span>
          <span>Created ${escapeHtml(createdAt)}</span>
          <span>Last used ${escapeHtml(lastAccessedAt)}</span>
        </div>
        <div class="card-actions">
          <button class="secondary" type="button" data-action="copy" data-code="${escapeHtml(link.code)}">Copy</button>
          <button class="danger" type="button" data-action="delete" data-code="${escapeHtml(link.code)}">Delete</button>
        </div>
      </article>
    `;
  }).join('');
}

async function request(url, options) {
  const response = await fetch(url, options);

  if (response.status === 204) {
    return null;
  }

  const payload = await response.json();

  if (!response.ok) {
    throw new Error(payload.message || 'Request failed.');
  }

  return payload;
}

function setMessage(value, isError = false) {
  message.textContent = value;
  message.classList.toggle('error', isError);
}

function formatDate(value) {
  return new Date(value).toLocaleString();
}

function escapeHtml(value) {
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#039;');
}

loadLinks();
