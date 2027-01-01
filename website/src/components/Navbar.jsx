import { useEffect, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Menu, Moon, Sparkles, Sun, X } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';

export default function Navbar({ t, lang, onToggleLang, mode, onCycleMode }) {
  const [scrolled, setScrolled] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 24);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  const links = [
    { id: 'features', label: t.navFeatures },
    { id: 'bento', label: t.navBento },
    { id: 'compare', label: t.navCompare },
    { id: 'faq', label: t.navFaq },
  ];

  return (
    <header className={`ob-nav-wrap ${scrolled ? 'is-scrolled' : ''}`}>
      <nav className="ob-nav" aria-label="Primary">
        <a href="#raqeem-top" className="ob-brand">
          <img src={APP_ASSETS.icon} alt="Raqeem" />
          <span>{t.brand}</span>
        </a>

        <div className="ob-nav-links">
          {links.map((item) => (
            <a key={item.id} href={`#${item.id}`}>
              {item.label}
            </a>
          ))}
        </div>

        <div className="ob-nav-right">
          <button
            type="button"
            className="ob-chip-btn"
            onClick={onCycleMode}
            aria-label="Theme mode"
          >
            {mode === 'light' ? <Sun size={14} /> : mode === 'amoled' ? <Sparkles size={14} /> : <Moon size={14} />}
            <span className="ob-hide-sm">{t.modes[mode]}</span>
          </button>

          <button type="button" className="ob-chip-btn" onClick={onToggleLang}>
            {lang === 'ar' ? 'EN' : 'عربي'}
          </button>

          <a className="ob-pill-cta ob-pill-sm" href={LINKS.apkDirect}>
            {t.navDownload}
          </a>

          <button
            type="button"
            className="ob-burger"
            onClick={() => setMobileOpen((v) => !v)}
            aria-label="Menu"
          >
            {mobileOpen ? <X size={18} /> : <Menu size={18} />}
          </button>
        </div>
      </nav>

      <AnimatePresence>
        {mobileOpen && (
          <motion.div
            className="ob-mobile-menu"
            initial={{ opacity: 0, y: -8 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -8 }}
            transition={{ duration: 0.2 }}
          >
            {links.map((item) => (
              <a key={item.id} href={`#${item.id}`} onClick={() => setMobileOpen(false)}>
                {item.label}
              </a>
            ))}
          </motion.div>
        )}
      </AnimatePresence>
    </header>
  );
}
