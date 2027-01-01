import { motion } from 'framer-motion';
import { Download, Smartphone, Tablet, Code2, Apple } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';

const PLATFORM_ICONS = [Smartphone, Tablet, Code2, Apple];

export default function Hero({ t }) {
  const anim = (delay) => ({
    initial: { opacity: 0, y: 22, filter: 'blur(6px)' },
    animate: { opacity: 1, y: 0, filter: 'blur(0px)' },
    transition: { duration: 0.7, delay, ease: [0.16, 1, 0.3, 1] },
  });

  return (
    <section className="hero-center" id="raqeem-top">
      <div className="hero-grid-bg" aria-hidden="true" />
      <div className="container hero-center-inner">
        <motion.div
          className="hero-mark-wrap"
          initial={{ opacity: 0, scale: 0.84 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.75, ease: [0.16, 1, 0.3, 1] }}
        >
          <div className="hero-mark-halo" aria-hidden="true" />
          <motion.div
            className="hero-mark"
            whileHover={{ scale: 1.06, rotate: -2 }}
            transition={{ type: 'spring', stiffness: 320, damping: 20 }}
          >
            <img src={APP_ASSETS.icon} alt="Raqeem" />
          </motion.div>
        </motion.div>

        <motion.h1 className="hero-wordmark" {...anim(0.08)}>
          {t.heroTitle}
        </motion.h1>

        <motion.p className="hero-lead" {...anim(0.16)}>
          {t.heroSubtitle}
        </motion.p>

        <motion.div className="hero-primary-cta" {...anim(0.24)}>
          <motion.a
            whileHover={{ y: -2, scale: 1.015 }}
            whileTap={{ scale: 0.97 }}
            transition={{ type: 'spring', stiffness: 400, damping: 24 }}
            className="btn btn-primary btn-lg btn-shimmer"
            href={LINKS.apkDirect}
          >
            <Download size={18} />
            <span>{t.heroCta}</span>
            <span className="btn-meta">{t.heroVersion}</span>
          </motion.a>
        </motion.div>

        <motion.div className="hero-platforms" {...anim(0.32)}>
          {t.platforms.map((p, idx) => {
            const Icon = PLATFORM_ICONS[idx] || Smartphone;
            return (
              <motion.div
                key={p.label}
                whileHover={{ y: -2 }}
                transition={{ type: 'spring', stiffness: 380, damping: 24 }}
                className={`platform-chip ${p.active ? 'is-active' : 'is-soon'}`}
              >
                <Icon size={14} />
                <strong>{p.label}</strong>
                <span>{p.status}</span>
              </motion.div>
            );
          })}
        </motion.div>
      </div>
    </section>
  );
}
