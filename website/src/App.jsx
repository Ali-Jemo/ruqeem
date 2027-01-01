import { useEffect, useState } from 'react';
import { motion, useScroll, useSpring } from 'framer-motion';
import { APP_ASSETS } from './data/assets';
import { I18N } from './data/content';
import { useLivePrayerClock } from './hooks/useLivePrayerClock';
import { useSmartTheme } from './hooks/useSmartTheme';
import Navbar from './components/Navbar';
import Hero from './components/Hero';
import FeaturesBento from './components/FeaturesBento';
import ComparisonSection from './components/ComparisonSection';
import ArtworkGallery from './components/ArtworkGallery';
import ThemeStudio from './components/ThemeStudio';
import DownloadSection from './components/DownloadSection';

export default function App() {
  const [lang, setLang] = useState('ar');
  const t = I18N[lang];
  const theme = useSmartTheme();
  const clock = useLivePrayerClock(lang);

  const { scrollYProgress } = useScroll();
  const scaleX = useSpring(scrollYProgress, { stiffness: 180, damping: 28, restDelta: 0.001 });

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
    <>
      <div className="scroll-progress" aria-hidden="true">
        <motion.div className="scroll-progress-bar" style={{ scaleX }} />
      </div>

      <div className="ambient-bg" aria-hidden="true">
        <div className="ambient-orb orb-1" />
        <div className="ambient-orb orb-2" />
        <div className="ambient-orb orb-3" />
      </div>
      <div className="micro-grid" aria-hidden="true" />

      <Navbar
        t={t}
        lang={lang}
        onToggleLang={() => setLang((prev) => (prev === 'ar' ? 'en' : 'ar'))}
        modeSelection={theme.modeSelection}
        onSelectMode={theme.setModeSelection}
      />

      <main id="top">
        <Hero
          t={t}
          lang={lang}
          clock={clock}
          modeSelection={theme.modeSelection}
          resolvedMode={theme.resolvedMode}
          onCycleTheme={theme.cycleTheme}
        />

        <div className="sec-divider" />
        <FeaturesBento t={t} />

        <div className="sec-divider" />
        <ComparisonSection t={t} />

        <div className="sec-divider" />
        <ArtworkGallery />

        <div className="sec-divider" />
        <ThemeStudio
          t={t}
          lang={lang}
          themeId={theme.themeId}
          setThemeId={theme.setThemeId}
          resolvedMode={theme.resolvedMode}
          setModeSelection={theme.setModeSelection}
          surface={theme.surface}
          setSurface={theme.setSurface}
          activeTheme={theme.activeTheme}
        />

        <div className="sec-divider" />
        <DownloadSection t={t} />
      </main>
    </>
  );
}
