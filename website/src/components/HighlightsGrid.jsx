import { Bell, BookOpen, Check, Search, Sparkles } from 'lucide-react';
import { THEMES } from '../data/themes';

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

  return (
    <section className="section" id="highlights">
      <div className="container">
        <div className="section-head-center">
          <h2>{t.highlightsTitle}</h2>
        </div>

        <div className="highlights-grid">
          {/* Card 1: Offline Library */}
          <article className="hl-card">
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
          </article>

          {/* Card 2: Background Adhan Notification Shade (Netron-inspired) */}
          <article className="hl-card">
            <div className="hl-copy">
              <h3>{adhanCard.title}</h3>
              <p>{adhanCard.desc}</p>
            </div>
            <div className="hl-visual">
              <div className="notif-shade">
                <div className="notif-card is-primary">
                  <div className="notif-meta">
                    <span className="notif-app">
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
          </article>

          {/* Card 3: Smart Dua Reader */}
          <article className="hl-card">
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
                  <div className="mini-reader-progress-fill" />
                </div>
                <p className="mini-reader-arabic">
                  اللَّهُمَّ إِنِّي أَسْأَلُكَ بِرَحْمَتِكَ الَّتِي وَسِعَتْ كُلَّ شَيْءٍ، وَبِقُوَّتِكَ الَّتِي قَهَرْتَ بِهَا كُلَّ شَيْءٍ، وَخَضَعَ لَهَا كُلُّ شَيْءٍ...
                </p>
              </div>
            </div>
          </article>

          {/* Card 4: Live 12-Theme & Mode Studio */}
          <article className="hl-card">
            <div className="hl-copy">
              <h3>{themesCard.title}</h3>
              <p>{themesCard.desc}</p>
            </div>
            <div className="hl-visual">
              <div className="mini-studio">
                <div className="mini-mode-row">
                  {(['auto', 'light', 'dark', 'amoled']).map((m) => (
                    <button
                      key={m}
                      type="button"
                      className={`mini-mode-pill ${modeSelection === m ? 'active' : ''}`}
                      onClick={() => setModeSelection(m)}
                    >
                      {t.modeLabels[m]}
                    </button>
                  ))}
                </div>
                <div className="mini-swatches">
                  {THEMES.map((th) => {
                    const active = th.id === themeId;
                    return (
                      <button
                        key={th.id}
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
                      </button>
                    );
                  })}
                </div>
                <div className="mini-lib-foot">
                  <Sparkles size={13} />
                  <span>{lang === 'ar' ? 'اضغط أي لون لتطبيقه فوراً على كامل الموقع' : 'Click any palette to preview live'}</span>
                </div>
              </div>
            </div>
          </article>
        </div>
      </div>
    </section>
  );
}
