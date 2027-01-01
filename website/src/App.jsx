import { useEffect, useState } from 'react';
import { MotionConfig, motion, useScroll, useSpring } from 'framer-motion';
import { APP_ASSETS } from './data/assets';
import { I18N } from './data/content';
import { useLivePrayerClock } from './hooks/useLivePrayerClock';
import { useSmartTheme } from './hooks/useSmartTheme';
import Navbar from './components/Navbar';
import Hero from './components/Hero';
import FeatureShowcase from './components/FeatureShowcase';
import HighlightsGrid from './components/HighlightsGrid';
import DevicesSection from './components/DevicesSection';
import ComparisonSection from './components/ComparisonSection';
import FaqSection from './components/FaqSection';
import FinalCtaFooter from './components/FinalCtaFooter';

export default function App() {
  const [lang, setLang] = useState('ar');
  const t = I18N[lang];
  const theme = useSmartTheme();
  const clock = useLivePrayerClock(lang);

  const { scrollYProgress } = useScroll();
  const scaleX = useSpring(scrollYProgress, {
    stiffness: 180,
    damping: 28,
    restDelta: 0.001,
  });

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = t.dir;
  }, [lang, t.dir]);

  useEffect(() => {
    let link = document.querySelector("link[rel='icon']");
    if (!link) {
      link = document.createElement('link');
      link.rel = 'icon';
      link.type = 'image/webp';
      document.head.appendChild(link);
    }
    link.href = APP_ASSETS.icon;
  }, []);

  return (
    <MotionConfig reducedMotion="user">
      <div className="scroll-progress" aria-hidden="true">
        <motion.div className="scroll-progress-bar" style={{ scaleX }} />
      </div>

      <div className="ambient-glow" aria-hidden="true" />

      <Navbar
        t={t}
        lang={lang}
        onToggleLang={() => setLang((prev) => (prev === 'ar' ? 'en' : 'ar'))}
        modeSelection={theme.modeSelection}
        resolvedMode={theme.resolvedMode}
        onSelectMode={theme.setModeSelection}
      />

      <main>
        <Hero t={t} />

        <FeatureShowcase
          t={t}
          lang={lang}
          clock={clock}
          onCycleTheme={theme.cycleTheme}
        />

        <HighlightsGrid
          t={t}
          lang={lang}
          clock={clock}
          themeId={theme.themeId}
          setThemeId={theme.setThemeId}
          modeSelection={theme.modeSelection}
          setModeSelection={theme.setModeSelection}
        />

        <DevicesSection t={t} lang={lang} clock={clock} />

        <ComparisonSection t={t} lang={lang} />

        <FaqSection t={t} />

        <FinalCtaFooter t={t} lang={lang} />
      </main>
    </MotionConfig>
  );
}
