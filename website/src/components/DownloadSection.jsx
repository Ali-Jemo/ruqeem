import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Check, ChevronDown, Copy, Download } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS, RELEASES } from '../data/content';

function onGlowMove(e) {
  const rect = e.currentTarget.getBoundingClientRect();
  e.currentTarget.style.setProperty('--mx', `${e.clientX - rect.left}px`);
  e.currentTarget.style.setProperty('--my', `${e.clientY - rect.top}px`);
}

export default function DownloadSection({ t }) {
  const [openTag, setOpenTag] = useState('v1.6.0');
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(LINKS.cloneCmd);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      setCopied(false);
    }
  };

  return (
    <>
      <section className="block" id="download">
        <div className="container">
          <motion.div
            className="section-head"
            initial={{ opacity: 0, y: 18 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.25 }}
            transition={{ duration: 0.55 }}
          >
            <div className="section-head-copy">
              <span className="eyebrow">{t.dlEyebrow}</span>
              <h2 className="section-title">{t.dlTitle}</h2>
              <p className="section-desc">{t.dlDesc}</p>
            </div>
          </motion.div>

          <div className="release-grid">
            <motion.div
              className="download-hero glow-card"
              onPointerMove={onGlowMove}
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.55 }}
            >
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: 14, marginBottom: 18 }}>
                  <img
                    src={APP_ASSETS.icon}
                    alt="أيقونة رقيم"
                    style={{ width: 58, height: 58, borderRadius: 16 }}
                  />
                  <div>
                    <h3 style={{ fontSize: '1.35rem', fontWeight: 800 }}>Raqeem v1.6.0</h3>
                    <span style={{ color: 'var(--muted)', fontSize: '0.85rem' }}>
                      تطوير شركة Jemo · شهادة إنتاج رسمية (Ali-Jemo / Karbala)
                    </span>
                  </div>
                </div>
                <p style={{ color: 'var(--muted)', fontSize: '0.94rem', marginBottom: 22 }}>
                  يتضمّن المكتبة الإسلامية الكاملة (228 دعاءً وزيارة و470 حكمة من نهج البلاغة) ومحرك الزجاج السائل الخفيف v3 المتوافق مع أندرويد 7–17.
                </p>
                <div className="dl-meta">
                  <div className="dl-meta-item">
                    <strong>7.34 MB</strong>
                    <span>حجم الـ APK</span>
                  </div>
                  <div className="dl-meta-item">
                    <strong>Android 7+</strong>
                    <span>Min SDK 24</span>
                  </div>
                  <div className="dl-meta-item">
                    <strong>28 / 28</strong>
                    <span>اختبارات ناجحة</span>
                  </div>
                </div>
              </div>

              <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
                <a className="btn btn-primary" href={LINKS.apkDirect}>
                  <Download size={18} />
                  <span>تحميل Raqeem-v1.6.0.apk</span>
                </a>
                <a className="btn btn-ghost" href={LINKS.apkMirror} target="_blank" rel="noopener noreferrer">
                  رابط بديل مباشر
                </a>
                <a className="btn btn-ghost" href={LINKS.releases} target="_blank" rel="noopener noreferrer">
                  كل الإصدارات
                </a>
              </div>
            </motion.div>

            <motion.div
              className="changelog-card"
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.55, delay: 0.08 }}
            >
              <h3 style={{ fontSize: '1.06rem', fontWeight: 800, marginBottom: 4 }}>سجل التحديثات الأخيرة</h3>

              {RELEASES.map((rel) => {
                const isOpen = openTag === rel.tag;
                return (
                  <div key={rel.tag} className="release-item">
                    <button
                      type="button"
                      className="release-trigger"
                      onClick={() => setOpenTag(isOpen ? '' : rel.tag)}
                    >
                      <span className="release-tag">{rel.tag}</span>
                      <span className="release-title">{rel.title}</span>
                      <ChevronDown
                        size={16}
                        style={{
                          transform: isOpen ? 'rotate(180deg)' : 'rotate(0deg)',
                          transition: 'transform 220ms ease',
                        }}
                      />
                    </button>
                    <AnimatePresence initial={false}>
                      {isOpen && (
                        <motion.div
                          initial={{ height: 0, opacity: 0 }}
                          animate={{ height: 'auto', opacity: 1 }}
                          exit={{ height: 0, opacity: 0 }}
                          transition={{ duration: 0.24 }}
                          style={{ overflow: 'hidden' }}
                        >
                          <div className="release-body">
                            {rel.notes}
                            <br />
                            <a href={rel.url} target="_blank" rel="noopener noreferrer">
                              تفاصيل الإصدار على GitHub ←
                            </a>
                          </div>
                        </motion.div>
                      )}
                    </AnimatePresence>
                  </div>
                );
              })}
            </motion.div>
          </div>

          <motion.div
            className="tech-strip"
            id="opensource"
            initial={{ opacity: 0, y: 18 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.55 }}
          >
            <div>
              <strong style={{ display: 'block', fontSize: '1.02rem', marginBottom: 3 }}>
                {t.devTitle}
              </strong>
              <span style={{ color: 'var(--muted)', fontSize: '0.85rem' }}>{t.devDesc}</span>
            </div>
            <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 10 }}>
              <div className="clone-chip">
                <span>{LINKS.cloneCmd}</span>
                <button type="button" className="copy-btn" onClick={handleCopy}>
                  {copied ? (
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                      <Check size={12} /> تم النسخ
                    </span>
                  ) : (
                    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 4 }}>
                      <Copy size={12} /> نسخ
                    </span>
                  )}
                </button>
              </div>
              <a
                className="btn btn-ghost btn-sm"
                href={LINKS.sourceRepo}
                target="_blank"
                rel="noopener noreferrer"
              >
                تصفّح الكود ←
              </a>
            </div>
          </motion.div>
        </div>
      </section>

      <footer>
        <div className="container footer-row">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <img
              src={APP_ASSETS.icon}
              alt="رقيم"
              style={{ width: 26, height: 26, borderRadius: 8 }}
            />
            <span>
              <strong style={{ color: 'var(--text)' }}>رقيم (ruqeem)</strong> — وفي ذلك فليتنافس المتنافسون · تطوير شركة Jemo
            </span>
          </div>
          <div className="footer-links">
            <a href={LINKS.sourceRepo} target="_blank" rel="noopener noreferrer">مستودع الكود</a>
            <a href={LINKS.releasesRepo} target="_blank" rel="noopener noreferrer">صفحة الإصدارات</a>
            <a href={LINKS.apkDirect}>تحميل v1.6.0 APK</a>
          </div>
        </div>
      </footer>
    </>
  );
}
