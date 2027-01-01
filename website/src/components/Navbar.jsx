import { useEffect, useState } from 'react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';

export default function Navbar({
  t,
  lang,
  onToggleLang,
  modeSelection,
  onSelectMode,
}) {
  const [activeId, setActiveId] = useState('');

  useEffect(() => {
    const sections = document.querySelectorAll('section[id]');
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((en) => {
          if (en.isIntersecting) setActiveId(en.target.id);
        });
      },
      { rootMargin: '-40% 0px -50% 0px' }
    );
    sections.forEach((s) => observer.observe(s));
    return () => observer.disconnect();
  }, []);

  const links = [
    { id: 'features', label: t.navFeatures },
    { id: 'compare', label: t.navCompare },
    { id: 'visuals', label: t.navVisuals },
    { id: 'themes', label: t.navThemes },
    { id: 'download', label: t.navDownload },
  ];

  const modes = [
    { id: 'auto', label: t.modeAuto },
    { id: 'light', label: t.modeLight },
    { id: 'dark', label: t.modeDark },
    { id: 'amoled', label: 'AMOLED' },
  ];

  return (
    <div className="nav-wrap">
      <nav className="navbar" aria-label="التنقل الرئيسي">
        <a className="brand" href="#top">
          <img src={APP_ASSETS.icon} alt="شعار تطبيق رقيم" />
          <div className="brand-text">
            <span className="brand-ar">{t.brandAr}</span>
            <span className="brand-en">ruqeem · jemo</span>
          </div>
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
          <div className="mode-switch" role="group" aria-label="وضع الإضاءة الذكي">
            {modes.map((m) => (
              <button
                key={m.id}
                type="button"
                className={`mode-btn ${modeSelection === m.id ? 'active' : ''}`}
                onClick={() => onSelectMode(m.id)}
              >
                {m.label}
              </button>
            ))}
          </div>
          <button type="button" className="lang-btn" onClick={onToggleLang}>
            {lang === 'ar' ? 'EN' : 'عربي'}
          </button>
          <a className="btn btn-primary btn-sm btn-nav-dl" href={LINKS.apkDirect}>
            {t.navCta}
          </a>
        </div>
      </nav>
    </div>
  );
}
