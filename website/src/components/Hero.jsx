import { useEffect, useState } from 'react';
import { motion } from 'framer-motion';
import { Download, GitBranch, Moon, Sparkles, Sun } from 'lucide-react';
import { LINKS } from '../data/content';
import InteractivePhone from './InteractivePhone';

function CountUp({ to, decimals = 0, suffix = '' }) {
  const [val, setVal] = useState(to);

  useEffect(() => {
    let raf;
    const duration = 900;
    const start = performance.now();
    const tick = (now) => {
      const p = Math.min(1, (now - start) / duration);
      const eased = 1 - Math.pow(1 - p, 3);
      setVal(to * eased);
      if (p < 1) raf = requestAnimationFrame(tick);
    };
    raf = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(raf);
  }, [to]);

  return <>{decimals ? val.toFixed(decimals) : Math.round(val)}{suffix}</>;
}

export default function Hero({
  t,
  lang,
  clock,
  modeSelection,
  resolvedMode,
  onCycleTheme,
}) {
  const skyText = (() => {
    if (modeSelection === 'auto') {
      return lang === 'ar'
        ? resolvedMode === 'light' ? 'تلقائي · نهار' : 'تلقائي · ليل'
        : resolvedMode === 'light' ? 'Auto · Day' : 'Auto · Night';
    }
    const ar = { light: 'نهاري يدوي', dark: 'ليلي يدوي', amoled: 'AMOLED نقي' };
    const en = { light: 'Light', dark: 'Dark', amoled: 'Pure AMOLED' };
    return (lang === 'ar' ? ar : en)[resolvedMode];
  })();

  const item = (delay) => ({
    initial: { opacity: 0, y: 20 },
    animate: { opacity: 1, y: 0 },
    transition: { duration: 0.65, delay, ease: [0.16, 1, 0.3, 1] },
  });

  return (
    <section className="hero">
      <div className="container hero-grid">
        <div className="hero-copy">
          <motion.div className="hero-badges" {...item(0.04)}>
            <div className="version-pill">
              <span className="pulse-dot" />
              <span>{t.heroBadge}</span>
            </div>
            <div className="sky-pill" title="يتبدّل المظهر تلقائياً حسب ساعتك المحلية">
              {resolvedMode === 'light' ? (
                <Sun size={14} style={{ color: 'var(--gold)' }} />
              ) : resolvedMode === 'amoled' ? (
                <Sparkles size={14} style={{ color: 'var(--gold)' }} />
              ) : (
                <Moon size={14} style={{ color: 'var(--gold)' }} />
              )}
              <strong>{skyText}</strong>
              <span>{clock.clockStr}</span>
            </div>
          </motion.div>

          <motion.h1 className="hero-title" {...item(0.11)}>
            <span className="accent-word">{t.heroTitleLead}</span> {t.heroTitleRest}
          </motion.h1>

          <motion.p className="hero-subtitle" {...item(0.18)}>
            {t.heroSubtitle}
          </motion.p>

          <motion.div className="hero-cta" {...item(0.25)}>
            <a className="btn btn-primary" href={LINKS.apkDirect}>
              <Download size={18} />
              <span>{t.heroDownload}</span>
            </a>
            <a className="btn btn-ghost" href="#compare">
              {t.heroCompare}
            </a>
            <a
              className="btn btn-ghost"
              href={LINKS.sourceRepo}
              target="_blank"
              rel="noopener noreferrer"
            >
              <GitBranch size={17} />
              <span>GitHub</span>
            </a>
          </motion.div>

          <motion.div className="hero-stats" {...item(0.32)}>
            <div className="h-stat">
              <strong><CountUp to={7.34} decimals={2} suffix=" MB" /></strong>
              <span>{t.st1}</span>
            </div>
            <div className="h-stat">
              <strong><CountUp to={604} /></strong>
              <span>{t.st2}</span>
            </div>
            <div className="h-stat">
              <strong><CountUp to={228} suffix="+" /></strong>
              <span>{t.st3}</span>
            </div>
            <div className="h-stat">
              <strong><CountUp to={120} suffix="Hz" /></strong>
              <span>{t.st4}</span>
            </div>
          </motion.div>
        </div>

        <motion.div {...item(0.2)}>
          <InteractivePhone
            clock={clock}
            onCycleTheme={onCycleTheme}
            hintText={t.phoneHint}
          />
        </motion.div>
      </div>
    </section>
  );
}
