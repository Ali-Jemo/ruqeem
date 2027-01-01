import { motion } from 'framer-motion';
import { Bell, BookOpen, Check, Search, Sparkles } from 'lucide-react';
import { THEMES } from '../data/themes';

function handleSpotlight(e) {
  const rect = e.currentTarget.getBoundingClientRect();
  e.currentTarget.style.setProperty('--mx', `${e.clientX - rect.left}px`);
  e.currentTarget.style.setProperty('--my', `${e.clientY - rect.top}px`);
}

export default function HighlightsGrid({
  t,
  lang,
  clock,
  themeId,
  setThemeId,
  modeSelection,
  setModeSelection,
}) {
  const [offlineCard, adhanCard, readerCard, themesCard] = t.highlights;

  const libraryStats =
    lang === 'ar'
      ? [
          ['228', 'دعاء وزيارة كاملة'],
          ['54', 'الصحيفة السجادية'],
          ['470', 'حكمة من نهج البلاغة'],
          ['97', 'ذكراً مشكولاً'],
        ]
      : [
          ['228', 'Full Duas & Ziyarat'],
          ['54', 'Sahifa Sajjadiya'],
          ['470', 'Nahj al-Balagha Hikam'],
          ['97', 'Vocalized Adhkar'],
        ];

  const cardMotion = (idx) => ({
    initial: { opacity: 0, y: 24 },
    whileInView: { opacity: 1, y: 0 },
    viewport: { once: true, amount: 0.2 },
    transition: { duration: 0.58, delay: idx * 0.08, ease: [0.16, 1, 0.3, 1] },
  });

  return (
    <section className="section" id="highlights">
      <div className="container">
        <motion.div
          className="section-head-center"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
        >
          <h2>{t.highlightsTitle}</h2>
        </motion.div>

        <div className="highlights-grid">
          {/* Card 1: Offline Library */}
          <motion.article
            className="hl-card spotlight-card"
            onMouseMove={handleSpotlight}
            {...cardMotion(0)}
          >
            <div className="hl-copy">
              <h3>{offlineCard.title}</h3>
              <p>{offlineCard.desc}</p>
            </div>
            <div className="hl-visual">
              <div className="mini-lib-grid">
                {libraryStats.map(([num, label]) => (
                  <div key={label} className="mini-lib-pill">
                    <strong>{num}</strong>
                    <span>{label}</span>
                  </div>
                ))}
              </div>
              <div className="mini-lib-foot">
                <BookOpen size={13} />
                <span>{lang === 'ar' ? 'حزمة محلية مضغوطة 516 KB · تعمل 100% بدون نت' : 'Compressed 516 KB local pack · 100% Offline'}</span>
              </div>
            </div>
          </motion.article>

          {/* Card 2: Background Adhan Notification Shade */}
          <motion.article
            className="hl-card spotlight-card"
            onMouseMove={handleSpotlight}
            {...cardMotion(1)}
          >
            <div className="hl-copy">
              <h3>{adhanCard.title}</h3>
              <p>{adhanCard.desc}</p>
            </div>
            <div className="hl-visual">
              <div className="notif-shade">
                <div className="notif-card is-primary">
                  <div className="notif-meta">
                    <span className="notif-app">
                      <span className="live-pulse-dot" />
                      <Bell size={12} /> {t.brand} · {lang === 'ar' ? 'يعمل في الخلفية' : 'Running'}
                    </span>
                    <small>{clock.statusClock}</small>
                  </div>
                  <strong>
                    {lang === 'ar'
                      ? `الأذان القادم: ${clock.next.ar} (${clock.next.time})`
                      : `Next Adhan: ${clock.next.ar} (${clock.next.time})`}
                  </strong>
                  <p className="notif-sub">
                    {lang === 'ar' ? `المتبقي ${clock.countdown}` : `Remaining ${clock.countdown}`}
                  </p>
                  <div className="notif-actions">
                    <span>{lang === 'ar' ? 'فتح التطبيق' : 'Open'}</span>
                    <span>{lang === 'ar' ? 'صامت' : 'Silence'}</span>
                  </div>
                </div>
                <div className="notif-card">
                  <div className="notif-meta">
                    <span className="notif-app">{t.brand} · {lang === 'ar' ? 'تم التنبيه' : 'Completed'}</span>
                    <small>{lang === 'ar' ? 'اليوم' : 'Today'}</small>
                  </div>
                  <p className="notif-sub">
                    {lang === 'ar' ? 'تم تحديث جدول المواقيت لـ 7,239 مدينة محلياً.' : 'Offline prayer schedule synced locally.'}
                  </p>
                </div>
              </div>
            </div>
          </motion.article>

          {/* Card 3: Smart Dua Reader */}
          <motion.article
            className="hl-card spotlight-card"
            onMouseMove={handleSpotlight}
            {...cardMotion(2)}
          >
            <div className="hl-copy">
              <h3>{readerCard.title}</h3>
              <p>{readerCard.desc}</p>
            </div>
            <div className="hl-visual">
              <div className="mini-reader">
                <div className="mini-reader-bar">
                  <span className="mini-reader-title">
                    {lang === 'ar' ? 'دعاء كميل بن زياد' : 'Dua Kumayl'}
                  </span>
                  <span className="mini-reader-chip">
                    <Search size={11} /> {lang === 'ar' ? 'بحث بلا تشكيل' : 'Smart Search'}
                  </span>
                </div>
                <div className="mini-reader-progress">
                  <div className="mini-reader-progress-fill is-animated" />
                </div>
                <p className="mini-reader-arabic">
                  اللَّهُمَّ إِنِّي أَسْأَلُكَ بِرَحْمَتِكَ الَّتِي وَسِعَتْ كُلَّ شَيْءٍ، وَبِقُوَّتِكَ الَّتِي قَهَرْتَ بِهَا كُلَّ شَيْءٍ، وَخَضَعَ لَهَا كُلُّ شَيْءٍ...
                </p>
              </div>
            </div>
          </motion.article>

          {/* Card 4: Live 12-Theme & Mode Studio */}
          <motion.article
            className="hl-card spotlight-card"
            onMouseMove={handleSpotlight}
            {...cardMotion(3)}
          >
            <div className="hl-copy">
              <h3>{themesCard.title}</h3>
              <p>{themesCard.desc}</p>
            </div>
            <div className="hl-visual">
              <div className="mini-studio">
                <div className="mini-mode-row">
                  {(['auto', 'light', 'dark', 'amoled']).map((m) => (
                    <motion.button
                      key={m}
                      whileTap={{ scale: 0.94 }}
                      type="button"
                      className={`mini-mode-pill ${modeSelection === m ? 'active' : ''}`}
                      onClick={() => setModeSelection(m)}
                    >
                      {t.modeLabels[m]}
                    </motion.button>
                  ))}
                </div>
                <div className="mini-swatches">
                  {THEMES.map((th) => {
                    const active = th.id === themeId;
                    return (
                      <motion.button
                        key={th.id}
                        whileHover={{ y: -1 }}
                        whileTap={{ scale: 0.94 }}
                        type="button"
                        className={`mini-swatch ${active ? 'active' : ''}`}
                        onClick={() => setThemeId(th.id)}
                        title={lang === 'ar' ? th.nameAr : th.nameEn}
                        style={{ '--sw': th.dark }}
                      >
                        <span className="mini-swatch-dot">
                          {active && <Check size={11} />}
                        </span>
                        <span className="mini-swatch-name">
                          {lang === 'ar' ? th.nameAr.split(' ')[0] : th.nameEn}
                        </span>
                      </motion.button>
                    );
                  })}
                </div>
                <div className="mini-lib-foot">
                  <Sparkles size={13} />
                  <span>{lang === 'ar' ? 'اضغط أي لون لتطبيقه فوراً على كامل الموقع' : 'Click any palette to preview live'}</span>
                </div>
              </div>
            </div>
          </motion.article>
        </div>
      </div>
    </section>
  );
}
