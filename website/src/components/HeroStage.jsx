import { useRef } from 'react';
import { motion, useMotionValue, useScroll, useSpring, useTransform } from 'framer-motion';
import {
  ArrowUpLeft,
  BatteryFull,
  BookOpen,
  Compass,
  Download,
  Headphones,
  Home,
  Wifi,
} from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';
import CelestialCanvas from './CelestialCanvas';

export default function HeroStage({ t, lang, clock, mode }) {
  const sectionRef = useRef(null);
  const { scrollYProgress } = useScroll({
    target: sectionRef,
    offset: ['start start', 'end start'],
  });

  // Scroll-linked parallax & gentle perspective straighten
  const deviceY = useTransform(scrollYProgress, [0, 1], [0, -56]);
  const deviceScale = useTransform(scrollYProgress, [0, 0.7], [1, 0.96]);

  // Pointer 3D tilt spring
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

  return (
    <section className="ob-hero" id="raqeem-top" ref={sectionRef}>
      <CelestialCanvas mode={mode} />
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

        {/* Monumental 3D-Tilting Titanium Flagship Device Preview */}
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
              <div
                className="ob-flagship-bg"
                style={{ backgroundImage: `url(${APP_ASSETS.sanctuary})` }}
              />
              <div className="ob-flagship-scrim" />

              {/* Android Status Bar */}
              <div className="ob-status-bar">
                <span className="ob-mono">{clock.statusClock}</span>
                <div className="ob-punchhole" />
                <div className="ob-status-icons">
                  <Wifi size={12} />
                  <BatteryFull size={14} />
                </div>
              </div>

              {/* Live Sanctuary Content */}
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

                {/* Frosted Liquid Glass Bottom Dock */}
                <div className="ob-glass-dock">
                  <span className="is-active"><Home size={15} /></span>
                  <span><BookOpen size={15} /></span>
                  <span><Headphones size={15} /></span>
                  <span><Compass size={15} /></span>
                </div>
              </div>
            </div>
          </motion.div>
        </motion.div>
      </div>
    </section>
  );
}
