import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Check, ChevronDown, Copy, Download, GitBranch, Minus, Terminal } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { COMPARISON_ROWS, LINKS } from '../data/content';

const TIMELINE = [
  { tag: 'v1.6.0', labelAr: 'المكتبة الكاملة + Liquid Glass v3', labelEn: 'Full Library + Liquid Glass v3', url: 'https://github.com/Ali-Jemo/raqeem-releases/releases/tag/v1.6.0', latest: true },
  { tag: 'v1.5.1', labelAr: 'تباين الليلي و AMOLED', labelEn: 'Dark & AMOLED Contrast', url: 'https://github.com/Ali-Jemo/raqeem-releases/releases/tag/v1.5.1' },
  { tag: 'v1.5.0', labelAr: 'توازن لوني + 5 تشكيلات', labelEn: 'Eye-Comfort Palettes', url: 'https://github.com/Ali-Jemo/raqeem-releases/releases/tag/v1.5.0' },
  { tag: 'v1.3.0', labelAr: 'مصحف صفحتين للتابلت + DSP', labelEn: 'Tablet Split-View + DSP', url: 'https://github.com/Ali-Jemo/raqeem-releases/releases/tag/v1.3.0' },
];

export default function EditorialClosing({ t, lang }) {
  const [openFaq, setOpenFaq] = useState(0);
  const [copied, setCopied] = useState(false);

  const copyClone = () => {
    const cmd = 'git clone https://github.com/Ali-Jemo/ruqeem.git';
    if (navigator.clipboard) {
      navigator.clipboard.writeText(cmd).catch(() => {});
    }
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <>
      {/* Respectful Comparison */}
      <section className="ob-section" id="compare">
        <div className="ob-container">
          <motion.div
            className="ob-sec-head"
            initial={{ opacity: 0, y: 20 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.3 }}
            transition={{ duration: 0.6 }}
          >
            <span className="ob-kicker">{t.compareKicker}</span>
            <h2>{t.compareTitle}</h2>
            <p className="ob-sec-lead">{t.compareLead}</p>
          </motion.div>

          <div className="ob-cmp">
            <div className="ob-cmp-row ob-cmp-head">
              <div>{t.colFeature}</div>
              <div className="ob-cmp-brand">{t.colRaqeem}</div>
              <div>{t.colOther}</div>
            </div>
            {COMPARISON_ROWS.map((row) => (
              <div key={row.featureEn} className="ob-cmp-row">
                <div className="ob-cmp-feat">{lang === 'ar' ? row.featureAr : row.featureEn}</div>
                <div className="ob-cmp-yes">
                  <Check size={15} />
                  <span>{lang === 'ar' ? row.raqeemAr : row.raqeemEn}</span>
                </div>
                <div className="ob-cmp-no">
                  <Minus size={14} />
                  <span>{lang === 'ar' ? row.otherAr : row.otherEn}</span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* FAQ */}
      <section className="ob-section" id="faq">
        <div className="ob-container ob-faq-wrap">
          <div className="ob-sec-head">
            <h2>{t.faqTitle}</h2>
          </div>

          <div className="ob-faq-list">
            {t.faqs.map((item, i) => {
              const open = openFaq === i;
              return (
                <div key={item.q} className={`ob-faq-item ${open ? 'is-open' : ''}`}>
                  <button
                    type="button"
                    className="ob-faq-btn"
                    aria-expanded={open}
                    onClick={() => setOpenFaq(open ? -1 : i)}
                  >
                    <h3>{item.q}</h3>
                    <ChevronDown size={18} className="ob-faq-icon" />
                  </button>
                  <AnimatePresence initial={false}>
                    {open && (
                      <motion.div
                        initial={{ height: 0, opacity: 0 }}
                        animate={{ height: 'auto', opacity: 1 }}
                        exit={{ height: 0, opacity: 0 }}
                        transition={{ duration: 0.28, ease: [0.16, 1, 0.3, 1] }}
                        style={{ overflow: 'hidden' }}
                      >
                        <p className="ob-faq-ans">{item.a}</p>
                      </motion.div>
                    )}
                  </AnimatePresence>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Final CTA + Release Timeline + 1-Click Clone */}
      <section className="ob-section ob-final-cta" id="download">
        <div className="ob-container ob-final-inner">
          <h2>{t.ctaTitle}</h2>
          <p>{t.ctaSubtitle}</p>
          <div className="ob-hero-actions">
            <motion.a
              whileHover={{ y: -2, scale: 1.015 }}
              whileTap={{ scale: 0.97 }}
              className="ob-pill-cta ob-pill-lg"
              href={LINKS.apkDirect}
            >
              <Download size={18} />
              <span>{t.heroPrimaryCta}</span>
            </motion.a>
            <a
              className="ob-ghost-cta ob-pill-lg"
              href={LINKS.sourceRepo}
              target="_blank"
              rel="noopener noreferrer"
            >
              <GitBranch size={16} />
              <span>{t.heroSecondaryCta}</span>
            </a>
          </div>

          {/* Release Timeline Strip */}
          <div className="ob-timeline">
            {TIMELINE.map((r) => (
              <a
                key={r.tag}
                href={r.url}
                target="_blank"
                rel="noopener noreferrer"
                className={`ob-rel-chip ${r.latest ? 'is-latest' : ''}`}
              >
                <strong className="ob-mono">{r.tag}</strong>
                <span>{lang === 'ar' ? r.labelAr : r.labelEn}</span>
              </a>
            ))}
          </div>

          {/* 1-Click Developer Clone Bar */}
          <div className="ob-clone-bar">
            <Terminal size={14} />
            <code className="ob-mono">git clone https://github.com/Ali-Jemo/ruqeem.git</code>
            <button type="button" className="ob-copy-btn" onClick={copyClone}>
              {copied ? <Check size={13} /> : <Copy size={13} />}
              <span>{copied ? (lang === 'ar' ? 'تم النسخ' : 'Copied') : (lang === 'ar' ? 'نسخ' : 'Copy')}</span>
            </button>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="ob-footer">
        <div className="ob-container ob-footer-grid">
          <div>
            <a href="#raqeem-top" className="ob-brand">
              <img src={APP_ASSETS.icon} alt="Raqeem" />
              <span>{t.brand}</span>
            </a>
            <p className="ob-footer-copy">{t.footerCopy}</p>
          </div>
          <div className="ob-fcol">
            <h4>{lang === 'ar' ? 'التطبيق' : 'App'}</h4>
            <a href="#features">{t.navFeatures}</a>
            <a href="#bento">{t.navBento}</a>
            <a href="#engine">Liquid Glass v3</a>
            <a href="#compare">{t.navCompare}</a>
          </div>
          <div className="ob-fcol">
            <h4>{lang === 'ar' ? 'المصادر' : 'Resources'}</h4>
            <a href={LINKS.sourceRepo} target="_blank" rel="noopener noreferrer">GitHub · Ali-Jemo/ruqeem</a>
            <a href={LINKS.releases} target="_blank" rel="noopener noreferrer">{lang === 'ar' ? 'الإصدارات الرسمية' : 'Official Releases'}</a>
            <a href={LINKS.actions} target="_blank" rel="noopener noreferrer">GitHub Actions</a>
          </div>
        </div>
      </footer>
    </>
  );
}
