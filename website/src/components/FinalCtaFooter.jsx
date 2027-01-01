import { Download, GitBranch } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';

export default function FinalCtaFooter({ t, lang }) {
  return (
    <>
      <section className="section cta-section" id="download">
        <div className="container cta-box">
          <h2>{t.ctaTitle}</h2>
          <p>{t.ctaSubtitle}</p>
          <div className="cta-actions">
            <a className="btn btn-primary btn-lg" href={LINKS.apkDirect}>
              <Download size={18} />
              <span>{t.ctaPrimary}</span>
            </a>
            <a
              className="btn btn-ghost btn-lg"
              href={LINKS.sourceRepo}
              target="_blank"
              rel="noopener noreferrer"
            >
              <GitBranch size={17} />
              <span>{t.ctaSecondary}</span>
            </a>
          </div>
          <div className="cta-platforms">
            {t.platforms.map((p) => (
              <span key={p.label} className={p.active ? 'is-live' : ''}>
                <strong>{p.label}</strong> · {p.status}
              </span>
            ))}
          </div>
        </div>
      </section>

      <footer className="site-footer">
        <div className="container footer-grid">
          <div className="footer-brand-col">
            <a href="#raqeem-top" className="nav-brand">
              <img src={APP_ASSETS.icon} alt="Raqeem" className="nav-logo" />
              <span className="nav-brand-name">{t.brand}</span>
            </a>
            <p className="footer-copy">{t.footerCopy}</p>
          </div>

          <div className="footer-col">
            <h4>{t.footerCol1}</h4>
            <a href="#features">{t.navFeatures}</a>
            <a href="#highlights">{t.navHighlights}</a>
            <a href="#devices">{lang === 'ar' ? 'الأجهزة والتابلت' : 'Devices & Tablets'}</a>
          </div>

          <div className="footer-col">
            <h4>{t.footerCol2}</h4>
            <a href="#features">{lang === 'ar' ? 'المصحف 604 صفحة' : '604-Page Mushaf'}</a>
            <a href="#highlights">{lang === 'ar' ? 'المكتبة الإسلامية' : 'Offline Library'}</a>
            <a href="#features">{lang === 'ar' ? 'استوديو Mochy' : 'Mochy Audio Studio'}</a>
          </div>

          <div className="footer-col">
            <h4>{t.footerCol3}</h4>
            <a href={LINKS.sourceRepo} target="_blank" rel="noopener noreferrer">
              GitHub · Ali-Jemo/ruqeem
            </a>
            <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">
              {lang === 'ar' ? 'الإصدارات الرسمية (APK)' : 'Official APK Releases'}
            </a>
            <a href={LINKS.latestActionRun} target="_blank" rel="noopener noreferrer">
              {lang === 'ar' ? 'بناء GitHub Actions' : 'GitHub Actions Builds'}
            </a>
          </div>
        </div>
      </footer>
    </>
  );
}
