import { useRef, useState } from 'react';
import { AnimatePresence, motion, useMotionValue, useScroll, useSpring, useTransform } from 'framer-motion';
import {
  ArrowUpLeft,
  BatteryFull,
  BookOpen,
  Compass,
  Download,
  Headphones,
  Home,
  Pause,
  Play,
  Wifi,
} from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS, MUSHAF_VERSES } from '../data/content';
import CelestialCanvas from './CelestialCanvas';

export default function HeroStage({ t, lang, clock, mode, accentColor }) {
  const [dockTab, setDockTab] = useState('home'); // 'home' | 'mushaf' | 'audio' | 'qibla'
  const [heroPlaying, setHeroPlaying] = useState(true);
  const [heroVerse, setHeroVerse] = useState(0);

  const sectionRef = useRef(null);
  const { scrollYProgress } = useScroll({
    target: sectionRef,
    offset: ['start start', 'end start'],
  });

  const deviceY = useTransform(scrollYProgress, [0, 1], [0, -56]);
  const deviceScale = useTransform(scrollYProgress, [0, 0.7], [1, 0.96]);

  const mx = useMotionValue(0);
  const my = useMotionValue(0);
  const rotY = useSpring(useTransform(mx, [-0.5, 0.5], [-8, 8]), { stiffness: 180, damping: 24 });
  const rotX = useSpring(useTransform(my, [-0.5, 0.5], [7, -7]), { stiffness: 180, damping: 24 });

  const onPhoneMove = (e) => {
    const rect = e.currentTarget.getBoundingClientRect();
    mx.set((e.clientX - rect.left) / rect.width - 0.5);
    my.set((e.clientY - rect.top) / rect.height - 0.5);
  };
  const onPhoneLeave = () => {
    mx.set(0);
    my.set(0);
  };

  const reveal = (delay) => ({
    initial: { opacity: 0, y: 24, filter: 'blur(8px)' },
    animate: { opacity: 1, y: 0, filter: 'blur(0px)' },
    transition: { duration: 0.78, delay, ease: [0.16, 1, 0.3, 1] },
  });

  const bgImage =
    dockTab === 'audio'
      ? APP_ASSETS.najaf
      : dockTab === 'mushaf'
      ? APP_ASSETS.quran
      : APP_ASSETS.sanctuary;

  return (
    <section className="ob-hero" id="raqeem-top" ref={sectionRef}>
      <CelestialCanvas mode={mode} accentColor={accentColor} />
      <div className="ob-hero-vignette" aria-hidden="true" />

      <div className="ob-container ob-hero-inner">
        <motion.div className="ob-eyebrow-pill" {...reveal(0.02)}>
          <span className="ob-live-dot" />
          <span>{t.heroEyebrow}</span>
        </motion.div>

        <motion.h1 className="ob-hero-title" {...reveal(0.1)}>
          {t.heroTitle}
        </motion.h1>

        <motion.p className="ob-hero-sub" {...reveal(0.18)}>
          {t.heroSubtitle}
        </motion.p>

        <motion.div className="ob-hero-actions" {...reveal(0.26)}>
          <motion.a
            whileHover={{ y: -2, scale: 1.015 }}
            whileTap={{ scale: 0.97 }}
            className="ob-pill-cta ob-pill-lg"
            href={LINKS.apkDirect}
          >
            <Download size={18} />
            <span>{t.heroPrimaryCta}</span>
            <span className="ob-mono-tag">v1.6.0 · 7.34 MB</span>
          </motion.a>

          <motion.a
            whileHover={{ y: -2 }}
            whileTap={{ scale: 0.97 }}
            className="ob-ghost-cta ob-pill-lg"
            href={LINKS.sourceRepo}
            target="_blank"
            rel="noopener noreferrer"
          >
            <span>{t.heroSecondaryCta}</span>
            <ArrowUpLeft size={16} />
          </motion.a>
        </motion.div>

        <motion.div className="ob-platform-row" {...reveal(0.34)}>
          {t.platforms.map((p) => (
            <div key={p.label} className={`ob-plat ${p.active ? '' : 'is-dim'}`}>
              <strong>{p.label}</strong>
              <span>{p.status}</span>
            </div>
          ))}
        </motion.div>

        {/* Live Interactive 3D-Tilting Titanium Flagship Phone */}
        <motion.div
          className="ob-hero-stage"
          style={{ y: deviceY, scale: deviceScale }}
          initial={{ opacity: 0, y: 48 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.95, delay: 0.36, ease: [0.16, 1, 0.3, 1] }}
          onPointerMove={onPhoneMove}
          onPointerLeave={onPhoneLeave}
        >
          <div className="ob-stage-halo" aria-hidden="true" />
          <motion.div
            className="ob-flagship"
            style={{ rotateX: rotX, rotateY: rotY, transformPerspective: 1100 }}
          >
            <div className="ob-flagship-screen">
              <motion.div
                key={bgImage}
                initial={{ opacity: 0 }}
                animate={{ opacity: 0.52 }}
                transition={{ duration: 0.45 }}
                className="ob-flagship-bg"
                style={{ backgroundImage: `url(${bgImage})` }}
              />
              <div className="ob-flagship-scrim" />

              <div className="ob-status-bar">
                <span className="ob-mono">{clock.statusClock}</span>
                <div className="ob-punchhole" />
                <div className="ob-status-icons">
                  <Wifi size={12} />
                  <BatteryFull size={14} />
                </div>
              </div>

              <div className="ob-flagship-body">
                <div className="ob-app-top">
                  <div className="ob-app-id">
                    <img src={APP_ASSETS.icon} alt="" />
                    <div>
                      <strong>{t.brand}</strong>
                      <small>{lang === 'ar' ? 'كربلاء المقدسة · بدون إنترنت' : 'Karbala · Offline'}</small>
                    </div>
                  </div>
                  <span className="ob-hz-badge">120Hz</span>
                </div>

                <div className="ob-flagship-content">
                  <AnimatePresence mode="wait">
                    {dockTab === 'home' && (
                      <motion.div
                        key="home"
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0, y: -10 }}
                        transition={{ duration: 0.25 }}
                        className="ob-hero-tab-pane"
                      >
                        <div className="ob-prayer-hero-card">
                          <div className="ob-prayer-row">
                            <div>
                              <span className="ob-micro">{lang === 'ar' ? 'الصلاة القادمة' : 'Next Prayer'}</span>
                              <div className="ob-prayer-name">{clock.next.ar}</div>
                            </div>
                            <div className="ob-countdown ob-mono">{clock.countdown}</div>
                          </div>
                          <svg className="ob-arc-svg" viewBox="0 0 260 44" aria-hidden="true">
                            <path d="M12 36 Q130 -10 248 36" fill="none" stroke="rgba(255,255,255,0.18)" strokeWidth="2" />
                            <path
                              d="M12 36 Q130 -10 248 36"
                              fill="none"
                              stroke="var(--accent)"
                              strokeWidth="2.6"
                              strokeDasharray="260"
                              strokeDashoffset={clock.arcOffset}
                              strokeLinecap="round"
                            />
                            <circle cx={(clock.arcX / 210) * 260} cy={(clock.arcY / 38) * 44} r="5" fill="#E5C07B" />
                          </svg>
                        </div>

                        <div className="ob-prayer-strip">
                          {clock.schedule.map((item) => (
                            <div
                              key={item.id}
                              className={`ob-p-cell ${item.id === clock.next.id ? 'is-active' : ''}`}
                            >
                              <span>{item.ar}</span>
                              <strong className="ob-mono">{item.time}</strong>
                            </div>
                          ))}
                        </div>
                      </motion.div>
                    )}

                    {dockTab === 'mushaf' && (
                      <motion.div
                        key="mushaf"
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0, y: -10 }}
                        transition={{ duration: 0.25 }}
                        className="ob-hero-tab-pane"
                      >
                        <div className="ob-prayer-hero-card">
                          <span className="ob-micro">{lang === 'ar' ? 'سورة الفاتحة · اضغط أي آية للتفسير' : 'Al-Fatihah · Tap a verse'}</span>
                          <div className="ob-hero-verses">
                            {MUSHAF_VERSES.slice(0, 3).map((v, i) => (
                              <button
                                key={v.num}
                                type="button"
                                className={`ob-hero-v ${heroVerse === i ? 'is-on' : ''}`}
                                onClick={() => setHeroVerse(i)}
                              >
                                {v.text} <span>﴿{v.num}﴾</span>
                              </button>
                            ))}
                          </div>
                          <p className="ob-hero-tafsir">{MUSHAF_VERSES[heroVerse].tafsir}</p>
                        </div>
                      </motion.div>
                    )}

                    {dockTab === 'audio' && (
                      <motion.div
                        key="audio"
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0, y: -10 }}
                        transition={{ duration: 0.25 }}
                        className="ob-hero-tab-pane"
                      >
                        <div className="ob-prayer-hero-card">
                          <div className="ob-prayer-row">
                            <div>
                              <span className="ob-micro">Mochy DSP · 11 EQ</span>
                              <strong style={{ fontSize: '1.05rem', display: 'block', marginTop: '0.2rem' }}>
                                {lang === 'ar' ? 'سورة الرحمن — عبد الباسط' : 'Surah Ar-Rahman'}
                              </strong>
                            </div>
                            <button
                              type="button"
                              className="ch-play-fab"
                              onClick={() => setHeroPlaying((p) => !p)}
                              aria-label="Play pause"
                            >
                              {heroPlaying ? <Pause size={14} /> : <Play size={14} />}
                            </button>
                          </div>
                          <div className={`ob-wave-bars ${heroPlaying ? 'is-playing' : ''}`} aria-hidden="true">
                            {Array.from({ length: 18 }).map((_, i) => (
                              <span key={i} style={{ animationDelay: `${(i % 6) * 0.11}s` }} />
                            ))}
                          </div>
                        </div>
                      </motion.div>
                    )}

                    {dockTab === 'qibla' && (
                      <motion.div
                        key="qibla"
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        exit={{ opacity: 0, y: -10 }}
                        transition={{ duration: 0.25 }}
                        className="ob-hero-tab-pane ob-qibla-pane"
                      >
                        <div className="ob-compass-ring">
                          <motion.div
                            className="ob-compass-needle"
                            animate={{ rotate: [198, 206, 201, 204] }}
                            transition={{ duration: 4.5, repeat: Infinity, ease: 'easeInOut' }}
                          />
                          <div className="ob-compass-center">
                            <strong className="ob-mono">203°</strong>
                            <small>{lang === 'ar' ? 'اتجاه القبلة' : 'Qibla'}</small>
                          </div>
                        </div>
                      </motion.div>
                    )}
                  </AnimatePresence>
                </div>

                {/* Live Clickable Liquid Glass Bottom Dock */}
                <div className="ob-glass-dock" role="tablist" aria-label="Phone Preview Tabs">
                  {[
                    { id: 'home', Icon: Home, label: 'Home' },
                    { id: 'mushaf', Icon: BookOpen, label: 'Mushaf' },
                    { id: 'audio', Icon: Headphones, label: 'Audio' },
                    { id: 'qibla', Icon: Compass, label: 'Qibla' },
                  ].map(({ id, Icon, label }) => (
                    <button
                      key={id}
                      type="button"
                      role="tab"
                      aria-selected={dockTab === id}
                      aria-label={label}
                      className={dockTab === id ? 'is-active' : ''}
                      onClick={() => setDockTab(id)}
                    >
                      <Icon size={15} />
                    </button>
                  ))}
                </div>
              </div>
            </div>
          </motion.div>
          <span className="ob-stage-hint">
            {lang === 'ar' ? 'جرّب الضغط على شريط التنقل السفلي داخل الهاتف' : 'Try tapping the bottom dock inside the phone'}
          </span>
        </motion.div>
      </div>
    </section>
  );
}
