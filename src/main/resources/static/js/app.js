// Saved listings (stored in this browser only)
const KEY = 'roomly-saved';
const saved = new Set(JSON.parse(localStorage.getItem(KEY) || '[]'));
document.querySelectorAll('.save').forEach(btn => {
  const id = btn.dataset.id;
  const paint = () => { btn.classList.toggle('on', saved.has(id)); btn.innerHTML = saved.has(id) ? '&#9829;' : '&#9825;'; };
  paint();
  btn.addEventListener('click', e => {
    e.preventDefault(); e.stopPropagation();
    saved.has(id) ? saved.delete(id) : saved.add(id);
    localStorage.setItem(KEY, JSON.stringify([...saved])); paint();
  });
});
// Gallery thumbnails swap the main image
const big = document.getElementById('bigImg');
document.querySelectorAll('.thumb').forEach(t =>
  t.addEventListener('click', () => big.style.backgroundImage = `url(${t.dataset.src})`));
