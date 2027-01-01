import { useEffect, useState } from 'react';
import { Menu, Moon, Sparkles, Sun, X } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';

const MODE_ORDER = ['auto', 'light', 'dark', 'amoled'];

export default function Navbar({
  t,
  lang,
  onToggleLang,
  modeSelection,
  resolvedMode,
  onSelectMode,
}) {
  const [activeId, setActiveId] = useState('');
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const sections = document.querySelectorAll('section[id]');
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((en) => {
          if (en.isIntersecting) setActiveId(en.target.id);
        });
      },
      { rootMargin: '-38% 0px -52% 0px' }
    );
    sections.forEach((s) => observer.observe(s));
    return () => observer.disconnect();
  }, []);

  const links = [
    { id: 'features', label: t.navFeatures },
    { id: 'highlights', label: t.navHighlights },
    { id: 'compare', label: t.navCompare },
    { id: 'faq', label: t.navFaq },
  ];

  const cycleMode = () => {
    const next = MODE_ORDER[(MODE_ORDER.indexOf(modeSelection) + 1) % MODE_ORDER.length];
    onSelectMode(next);
  };

  return (
    <header className="nav-shell">
      <nav className="nav-inner" aria-label="Main navigation">
        <a className="nav-brand" href="#raqeem-top">
          <img src={APP_ASSETS.icon} alt="Raqeem icon" className="nav-logo" />
          <span className="nav-brand-name">{t.brand}</span>
        </a>

        <ul className="nav-links">
          {links.map((item) => (
            <li key={item.id}>
              <a
                href={`#${item.id}`}
                className={activeId === item.id ? 'active' : ''}
              >
                {item.label}
              </a>
            </li>
          ))}
        </ul>

        <div className="nav-actions">
          <button
            type="button"
            className="nav-icon-btn"
            onClick={cycleMode}
            title={t.modeLabels[modeSelection]}
            aria-label={t.modeLabels[modeSelection]}
          >
            {resolvedMode === 'light' ? (
              <Sun size={15} />
            ) : resolvedMode === 'amoled' ? (
              <Sparkles size={15} />
            ) : (
              <Moon size={15} />
            )}
            <span className="nav-mode-label">{t.modeLabels[modeSelection]}</span>
          </button>

          <button type="button" className="nav-icon-btn" onClick={onToggleLang}>
            {lang === 'ar' ? 'EN' : 'عربي'}
          </button>

          <a className="btn btn-primary btn-sm" href={LINKS.apkDirect}>
            {t.navDownload}
          </a>

          <button
            type="button"
            className="nav-menu-btn"
            onClick={() => setMobileOpen((v) => !v)}
            aria-label="Toggle menu"
          >
            {mobileOpen ? <X size={18} /> : <Menu size={18} />}
          </button>
        </div>
      </nav>

      {mobileOpen && (
        <div className="nav-mobile-drawer">
          {links.map((item) => (
            <a
              key={item.id}
              href={`#${item.id}`}
              onClick={() => setMobileOpen(false)}
            >
              {item.label}
            </a>
          ))}
        </div>
      )}
    </header>
  );
}
