import { motion } from 'framer-motion';
import { Download, Smartphone, Tablet, Code2, Apple } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { LINKS } from '../data/content';

const PLATFORM_ICONS = [Smartphone, Tablet, Code2, Apple];

export default function Hero({ t }) {
  const anim = (delay) => ({
    initial: { opacity: 0, y: 18 },
    animate: { opacity: 1, y: 0 },
    transition: { duration: 0.6, delay, ease: [0.22, 1, 0.36, 1] },
  });

  return (
    <section className="hero-center" id="raqeem-top">
      <div className="container hero-center-inner">
        <motion.div className="hero-mark" {...anim(0.03)}>
          <img src={APP_ASSETS.icon} alt="Raqeem" />
        </motion.div>

        <motion.h1 className="hero-wordmark" {...anim(0.09)}>
          {t.heroTitle}
        </motion.h1>

        <motion.p className="hero-lead" {...anim(0.16)}>
          {t.heroSubtitle}
        </motion.p>

        <motion.div className="hero-primary-cta" {...anim(0.22)}>
          <a className="btn btn-primary btn-lg" href={LINKS.apkDirect}>
            <Download size={18} />
            <span>{t.heroCta}</span>
            <span className="btn-meta">{t.heroVersion}</span>
          </a>
        </motion.div>

        <motion.div className="hero-platforms" {...anim(0.28)}>
          {t.platforms.map((p, idx) => {
            const Icon = PLATFORM_ICONS[idx] || Smartphone;
            return (
              <div
                key={p.label}
                className={`platform-chip ${p.active ? 'is-active' : 'is-soon'}`}
              >
                <Icon size={14} />
                <strong>{p.label}</strong>
                <span>{p.status}</span>
              </div>
            );
          })}
        </motion.div>
      </div>
    </section>
  );
}
