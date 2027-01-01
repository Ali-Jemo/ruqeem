import { BookOpen, Compass, Headphones, Moon, Smartphone, Tablet } from 'lucide-react';

export default function DevicesSection({ t, lang, clock }) {
  return (
    <section className="section" id="devices">
      <div className="container">
        <div className="section-head-center">
          <h2>{t.devicesTitle}</h2>
        </div>

        <div className="devices-grid">
          {/* Mobile Card */}
          <article className="device-card">
            <div className="device-preview">
              <div className="dev-phone-mock">
                <div className="dev-phone-top">
                  <span>{clock.statusClock}</span>
                  <strong>{t.brand}</strong>
                  <span>APK</span>
                </div>
                <div className="dev-phone-card">
                  <small>{lang === 'ar' ? 'الصلاة القادمة' : 'Next Prayer'}</small>
                  <strong>{clock.next.ar} · {clock.next.time}</strong>
                  <span className="dev-accent-pill">{clock.countdown}</span>
                </div>
                <div className="dev-phone-chips">
                  <span><BookOpen size={11} /> {lang === 'ar' ? 'المصحف' : 'Mushaf'}</span>
                  <span><Headphones size={11} /> Mochy</span>
                  <span><Compass size={11} /> {lang === 'ar' ? 'القبلة' : 'Qibla'}</span>
                </div>
              </div>
            </div>

            <div className="device-info">
              <div className="device-title-row">
                <Smartphone size={18} />
                <h3>{t.mobileTitle}</h3>
              </div>
              <p>{t.mobileDesc}</p>
              <div className="device-badges">
                <span className="dev-badge is-live">Android 7–17</span>
                <span className="dev-badge">iPhone · {lang === 'ar' ? 'قريباً' : 'soon'}</span>
              </div>
            </div>
          </article>

          {/* Tablet Split-View Card */}
          <article className="device-card">
            <div className="device-preview">
              <div className="dev-tablet-mock">
                <div className="dev-tablet-rail">
                  <span className="rail-dot active"><BookOpen size={12} /></span>
                  <span className="rail-dot"><Compass size={12} /></span>
                  <span className="rail-dot"><Headphones size={12} /></span>
                  <span className="rail-dot"><Moon size={12} /></span>
                </div>
                <div className="dev-tablet-pages">
                  <div className="tablet-page">
                    <small>{lang === 'ar' ? 'صفحة ١ · الفاتحة' : 'Page 1'}</small>
                    <p>بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ﴿٢﴾</p>
                  </div>
                  <div className="tablet-page">
                    <small>{lang === 'ar' ? 'صفحة ٢ · البقرة' : 'Page 2'}</small>
                    <p>الم ﴿١﴾ ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ هُدًى لِّلْمُتَّقِينَ ﴿٢﴾</p>
                  </div>
                </div>
              </div>
            </div>

            <div className="device-info">
              <span className="device-eyebrow">{t.tabletBadge}</span>
              <div className="device-title-row">
                <Tablet size={18} />
                <h3>{t.tabletTitle}</h3>
              </div>
              <p>{t.tabletDesc}</p>
              <div className="device-badges">
                <span className="dev-badge is-live">10"–14.6" Split-View</span>
                <span className="dev-badge is-live">{lang === 'ar' ? 'مصحف صفحتين' : '2-Page Mushaf'}</span>
              </div>
            </div>
          </article>
        </div>
      </div>
    </section>
  );
}
