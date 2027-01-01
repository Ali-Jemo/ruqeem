import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { Bell, BookOpen, ChevronLeft, ChevronRight, Search, Sliders, X } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { EQ_PRESETS, MUSHAF_SPREADS } from '../data/content';

function spotlight(e) {
  const r = e.currentTarget.getBoundingClientRect();
  e.currentTarget.style.setProperty('--mx', `${e.clientX - r.left}px`);
  e.currentTarget.style.setProperty('--my', `${e.clientY - r.top}px`);
}

const ARTWORK_ITEMS = [
  { src: APP_ASSETS.sanctuary, titleAr: 'واجهة الحرم والمواقيت', titleEn: 'Sanctuary & Prayer Backdrop' },
  { src: APP_ASSETS.quran,     titleAr: 'خلفية المصحف الشريف',  titleEn: 'Uthmani Mushaf Artwork' },
  { src: APP_ASSETS.najaf,     titleAr: 'النجف الأشرف',          titleEn: 'Najaf Al-Ashraf' },
  { src: APP_ASSETS.abbas,     titleAr: 'كربلاء — زيارة العباس', titleEn: 'Karbala Sanctuary' },
  { src: APP_ASSETS.arbaeen,   titleAr: 'دليل الزائر والأربعين',  titleEn: 'Visitor & Arbaeen Guide' },
];

export default function BentoExperience({ t, lang, clock }) {
  const [eqIdx, setEqIdx] = useState(1);
  const [spreadIdx, setSpreadIdx] = useState(0);
  const [lightbox, setLightbox] = useState(null);
  const eq = EQ_PRESETS[eqIdx];
  const spread = MUSHAF_SPREADS[spreadIdx];

  return (
    <section className="ob-section" id="bento">
      <div className="ob-container">
        <motion.div
          className="ob-sec-head"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.65, ease: [0.16, 1, 0.3, 1] }}
        >
          <span className="ob-kicker">{t.bentoKicker}</span>
          <h2>{t.bentoTitle}</h2>
        </motion.div>

        <div className="ob-bento">
          {/* Span-2: Parametric EQ + Offline Library Metrics */}
          <motion.article
            className="ob-bento-card ob-span-2 ob-spot"
            onPointerMove={spotlight}
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.6 }}
          >
            <div className="ob-bento-split">
              <div className="ob-bento-copy">
                <span className="ob-tag"><Sliders size={12} /> Mochy DSP · 516 KB Pack</span>
                <h3>{lang === 'ar' ? 'استوديو صوتي بارامتري ومكتبة كاملة بلا إنترنت' : 'Parametric DSP Studio & Complete Offline Library'}</h3>
                <p>
                  {lang === 'ar'
                    ? '228 دعاءً وزيارة، 54 من الصحيفة السجادية، 470 حكمة من نهج البلاغة، و570 تلاوة بمعادل صوتي فوري.'
                    : '228 full duas, 54 Sahifa Sajjadiya, 470 Nahj al-Balagha Hikam, and 570 recitations with real-time EQ.'}
                </p>
                <div className="ob-stat-strip">
                  <div><strong className="ob-mono">228</strong><span>{lang === 'ar' ? 'دعاء وزيارة' : 'Duas'}</span></div>
                  <div><strong className="ob-mono">54</strong><span>{lang === 'ar' ? 'السجادية' : 'Sahifa'}</span></div>
                  <div><strong className="ob-mono">470</strong><span>{lang === 'ar' ? 'حكمة' : 'Hikam'}</span></div>
                  <div><strong className="ob-mono">7.34<small>MB</small></strong><span>{lang === 'ar' ? 'الحجم' : 'APK'}</span></div>
                </div>
              </div>

              <div className="ob-eq-panel">
                <div className="ob-eq-pills">
                  {EQ_PRESETS.map((p, idx) => (
                    <button
                      key={p.id}
                      type="button"
                      className={idx === eqIdx ? 'is-active' : ''}
                      onClick={() => setEqIdx(idx)}
                    >
                      {lang === 'ar' ? p.labelAr : p.labelEn}
                    </button>
                  ))}
                </div>
                <svg viewBox="0 0 380 84" className="ob-eq-svg" aria-hidden="true">
                  <defs>
                    <linearGradient id="bentoEqGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="var(--accent)" stopOpacity="0.32" />
                      <stop offset="100%" stopColor="var(--accent)" stopOpacity="0" />
                    </linearGradient>
                  </defs>
                  <motion.path
                    d={`${eq.path} L 380 84 L 0 84 Z`}
                    fill="url(#bentoEqGrad)"
                    animate={{ d: `${eq.path} L 380 84 L 0 84 Z` }}
                    transition={{ duration: 0.45, ease: [0.16, 1, 0.3, 1] }}
                  />
                  <motion.path
                    d={eq.path}
                    fill="none"
                    stroke="var(--accent)"
                    strokeWidth="2.5"
                    animate={{ d: eq.path }}
                    transition={{ duration: 0.45, ease: [0.16, 1, 0.3, 1] }}
                  />
                </svg>
                <div className="ob-eq-bands ob-mono">
                  {eq.bands.map((b, i) => <span key={i}>{b}</span>)}
                </div>
              </div>
            </div>
          </motion.article>

          {/* Medium Card 1: Background Adhan Android Notification */}
          <motion.article
            className="ob-bento-card ob-spot"
            onPointerMove={spotlight}
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.6, delay: 0.06 }}
          >
            <div className="ob-bento-copy">
              <h3>{lang === 'ar' ? 'الأذان في الخلفية والإشعارات' : 'Background Adhan & Alerts'}</h3>
              <p>
                {lang === 'ar'
                  ? 'يعمل بدقة في الخلفية حتى عند إغلاق التطبيق مع تحكم مباشر من شريط الإشعارات.'
                  : 'Reliable background prayer alerts with instant notification shade controls.'}
              </p>
            </div>
            <div className="ob-notif-stack">
              <div className="ob-notif is-primary">
                <div className="ob-notif-top">
                  <span className="ob-notif-app"><span className="ob-live-dot" /> <Bell size={11} /> {t.brand}</span>
                  <span className="ob-mono">{clock.statusClock}</span>
                </div>
                <strong>{lang === 'ar' ? `الأذان القادم: ${clock.next.ar} (${clock.next.time})` : `Next: ${clock.next.ar} (${clock.next.time})`}</strong>
                <small className="ob-mono">{lang === 'ar' ? `المتبقي ${clock.countdown}` : `In ${clock.countdown}`}</small>
              </div>
            </div>
          </motion.article>

          {/* Medium Card 2: Smart Dua Reader */}
          <motion.article
            className="ob-bento-card ob-spot"
            onPointerMove={spotlight}
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.6, delay: 0.12 }}
          >
            <div className="ob-bento-copy">
              <h3>{lang === 'ar' ? 'قارئ الأدعية والزيارات الذكي' : 'Smart Dua & Ziyarat Reader'}</h3>
              <p>
                {lang === 'ar'
                  ? 'تمرير تلقائي سلس، بحث عربي يتجاهل التشكيل والهمزات، وخط أميري مريح للعين.'
                  : 'Smooth auto-scroll, diacritics-insensitive Arabic search, and crisp Amiri calligraphy.'}
              </p>
            </div>
            <div className="ob-dua-preview">
              <div className="ob-dua-bar">
                <span>{lang === 'ar' ? 'دعاء كميل بن زياد' : 'Dua Kumayl'}</span>
                <span className="ob-tag-sm"><Search size={10} /> {lang === 'ar' ? 'بحث ذكي' : 'Smart'}</span>
              </div>
              <p className="ob-amiri">
                اللَّهُمَّ إِنِّي أَسْأَلُكَ بِرَحْمَتِكَ الَّتِي وَسِعَتْ كُلَّ شَيْءٍ، وَبِقُوَّتِكَ الَّتِي قَهَرْتَ بِهَا كُلَّ شَيْءٍ...
              </p>
            </div>
          </motion.article>

          {/* Span-2: Interactive 2-Page Tablet Mushaf Spread */}
          <motion.article
            className="ob-bento-card ob-span-2 ob-spot"
            onPointerMove={spotlight}
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.6, delay: 0.1 }}
          >
            <div className="ob-tablet-head">
              <div>
                <span className="ob-tag"><BookOpen size={12} /> 10"–14.6" Tablet Split-View</span>
                <h3>{lang === 'ar' ? 'مصحف بصفحتين متقابلتين على التابلت' : '2-Page Open Mushaf on Tablets'}</h3>
              </div>
              <button
                type="button"
                className="ob-chip-btn"
                onClick={() => setSpreadIdx((s) => (s + 1) % MUSHAF_SPREADS.length)}
              >
                {lang === 'ar' ? <ChevronRight size={14} /> : <ChevronLeft size={14} />}
                <span>{lang === 'ar' ? 'تقليب الصفحة' : 'Flip Spread'}</span>
                {lang === 'ar' ? <ChevronLeft size={14} /> : <ChevronRight size={14} />}
              </button>
            </div>

            <div className="ob-tablet-frame">
              <AnimatePresence mode="wait">
                <motion.div
                  key={spreadIdx}
                  className="ob-tablet-spread"
                  initial={{ opacity: 0, rotateY: -8 }}
                  animate={{ opacity: 1, rotateY: 0 }}
                  exit={{ opacity: 0, rotateY: 8 }}
                  transition={{ duration: 0.35, ease: [0.16, 1, 0.3, 1] }}
                >
                  <div className="ob-mushaf-page">
                    <small>{lang === 'ar' ? spread.rightTitleAr : spread.rightTitleEn}</small>
                    <p className="ob-amiri">{spread.rightText}</p>
                  </div>
                  <div className="ob-mushaf-spine" aria-hidden="true" />
                  <div className="ob-mushaf-page">
                    <small>{lang === 'ar' ? spread.leftTitleAr : spread.leftTitleEn}</small>
                    <p className="ob-amiri">{spread.leftText}</p>
                  </div>
                </motion.div>
              </AnimatePresence>
            </div>
          </motion.article>
        </div>

        {/* Clickable Real App Artwork Strip with Lightbox */}
        <div className="ob-art-strip">
          {ARTWORK_ITEMS.map((item) => (
            <motion.button
              key={item.titleEn}
              type="button"
              className="ob-art-tile"
              whileHover={{ y: -4, scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
              transition={{ type: 'spring', stiffness: 320, damping: 24 }}
              onClick={() => setLightbox(item)}
            >
              <img src={item.src} alt={lang === 'ar' ? item.titleAr : item.titleEn} loading="lazy" />
              <span className="ob-art-cap">{lang === 'ar' ? item.titleAr : item.titleEn}</span>
            </motion.button>
          ))}
        </div>
      </div>

      <AnimatePresence>
        {lightbox && (
          <motion.div
            className="ob-lightbox"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={() => setLightbox(null)}
          >
            <motion.div
              className="ob-lightbox-inner"
              initial={{ scale: 0.92, opacity: 0 }}
              animate={{ scale: 1, opacity: 1 }}
              exit={{ scale: 0.92, opacity: 0 }}
              transition={{ type: 'spring', stiffness: 320, damping: 28 }}
              onClick={(e) => e.stopPropagation()}
            >
              <button
                type="button"
                className="ob-lightbox-close"
                onClick={() => setLightbox(null)}
                aria-label="Close"
              >
                <X size={18} />
              </button>
              <img src={lightbox.src} alt={lang === 'ar' ? lightbox.titleAr : lightbox.titleEn} />
              <p>{lang === 'ar' ? lightbox.titleAr : lightbox.titleEn}</p>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </section>
  );
}
