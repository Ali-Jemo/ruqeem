import { useEffect, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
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
  const [scrolled, setScrolled] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 18);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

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
    <header className={`nav-shell ${scrolled ? 'is-scrolled' : ''}`}>
      <nav className="nav-inner" aria-label="Main navigation">
        <a className="nav-brand" href="#raqeem-top">
          <img src={APP_ASSETS.icon} alt="Raqeem icon" className="nav-logo" />
          <span className="nav-brand-name">{t.brand}</span>
        </a>

        <ul className="nav-links">
          {links.map((item) => {
            const isActive = activeId === item.id;
            return (
              <li key={item.id} className="nav-link-item">
                <a
                  href={`#${item.id}`}
                  className={isActive ? 'active' : ''}
                >
                  {item.label}
                  {isActive && (
                    <motion.span
                      layoutId="nav-active-dot"
                      className="nav-active-pill"
                      transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                    />
                  )}
                </a>
              </li>
            );
          })}
        </ul>

        <div className="nav-actions">
          <motion.button
            whileTap={{ scale: 0.94 }}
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
          </motion.button>

          <motion.button
            whileTap={{ scale: 0.94 }}
            type="button"
            className="nav-icon-btn"
            onClick={onToggleLang}
          >
            {lang === 'ar' ? 'EN' : 'عربي'}
          </motion.button>

          <motion.a
            whileHover={{ y: -1 }}
            whileTap={{ scale: 0.96 }}
            className="btn btn-primary btn-sm"
            href={LINKS.apkDirect}
          >
            {t.navDownload}
          </motion.a>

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

      <AnimatePresence>
        {mobileOpen && (
          <motion.div
            initial={{ height: 0, opacity: 0 }}
            animate={{ height: 'auto', opacity: 1 }}
            exit={{ height: 0, opacity: 0 }}
            transition={{ duration: 0.24, ease: [0.16, 1, 0.3, 1] }}
            className="nav-mobile-drawer"
          >
            {links.map((item) => (
              <a
                key={item.id}
                href={`#${item.id}`}
                onClick={() => setMobileOpen(false)}
              >
                {item.label}
              </a>
            ))}
          </motion.div>
        )}
      </AnimatePresence>
    </header>
  );
}
