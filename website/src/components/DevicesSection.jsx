import { motion } from 'framer-motion';
import { BookOpen, Compass, Headphones, Moon, Smartphone, Tablet } from 'lucide-react';

function handleSpotlight(e) {
  const rect = e.currentTarget.getBoundingClientRect();
  e.currentTarget.style.setProperty('--mx', `${e.clientX - rect.left}px`);
  e.currentTarget.style.setProperty('--my', `${e.clientY - rect.top}px`);
}

export default function DevicesSection({ t, lang, clock }) {
  return (
    <section className="section" id="devices">
      <div className="container">
        <motion.div
          className="section-head-center"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
        >
          <h2>{t.devicesTitle}</h2>
        </motion.div>

        <div className="devices-grid">
          <motion.article
            className="device-card spotlight-card"
            onMouseMove={handleSpotlight}
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
          >
            <div className="device-preview">
              <motion.div
                className="dev-phone-mock"
                whileHover={{ y: -4 }}
                transition={{ type: 'spring', stiffness: 320, damping: 24 }}
              >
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
              </motion.div>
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
          </motion.article>

          <motion.article
            className="device-card spotlight-card"
            onMouseMove={handleSpotlight}
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.6, delay: 0.1, ease: [0.16, 1, 0.3, 1] }}
          >
            <div className="device-preview">
              <motion.div
                className="dev-tablet-mock"
                whileHover={{ y: -4 }}
                transition={{ type: 'spring', stiffness: 320, damping: 24 }}
              >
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
              </motion.div>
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
          </motion.article>
        </div>
      </div>
    </section>
  );
}
