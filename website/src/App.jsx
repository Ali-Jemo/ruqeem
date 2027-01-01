import { useEffect, useState } from 'react';
import { MotionConfig, motion, useScroll, useSpring } from 'framer-motion';
import { APP_ASSETS } from './data/assets';
import { I18N } from './data/content';
import { useLivePrayerClock } from './hooks/useLivePrayerClock';
import { useObsidianTheme } from './hooks/useObsidianTheme';
import Navbar from './components/Navbar';
import HeroStage from './components/HeroStage';
import InteractiveShowcase from './components/InteractiveShowcase';
import BentoExperience from './components/BentoExperience';
import EngineLab from './components/EngineLab';
import EditorialClosing from './components/EditorialClosing';

export default function App() {
  const [lang, setLang] = useState('ar');
  const t = I18N[lang];
  const theme = useObsidianTheme();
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
    <MotionConfig reducedMotion="user">
      <div className="ob-progress" aria-hidden="true">
        <motion.div className="ob-progress-bar" style={{ scaleX }} />
      </div>

      <Navbar
        t={t}
        lang={lang}
        onToggleLang={() => setLang((p) => (p === 'ar' ? 'en' : 'ar'))}
        mode={theme.mode}
        onCycleMode={theme.cycleMode}
      />

      <main>
        <HeroStage
          t={t}
          lang={lang}
          clock={clock}
          mode={theme.mode}
          accentColor={theme.activeAccent.color}
        />
        <InteractiveShowcase
          t={t}
          lang={lang}
          clock={clock}
          onCycleAccent={theme.cycleAccent}
        />
        <BentoExperience t={t} lang={lang} clock={clock} />
        <EngineLab
          lang={lang}
          accents={theme.accents}
          accentId={theme.accentId}
          setAccentId={theme.setAccentId}
        />
        <EditorialClosing t={t} lang={lang} />
      </main>
    </MotionConfig>
  );
}
