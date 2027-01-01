import { useEffect, useState } from 'react';

export function useObsidianTheme() {
  const [mode, setMode] = useState('dark'); // 'dark' | 'amoled' | 'light'
  const [accentId, setAccentId] = useState('emerald'); // 'emerald' | 'gold' | 'sapphire' | 'ruby'

  const ACCENTS = {
    emerald: { color: '#34D399', soft: 'rgba(52, 211, 153, 0.14)', glow: 'rgba(52, 211, 153, 0.30)', nameAr: 'زمردي', nameEn: 'Emerald' },
    gold:    { color: '#E5C07B', soft: 'rgba(229, 192, 123, 0.14)', glow: 'rgba(229, 192, 123, 0.30)', nameAr: 'ذهب النجف', nameEn: 'Najaf Gold' },
    sapphire:{ color: '#60A5FA', soft: 'rgba(96, 165, 250, 0.14)', glow: 'rgba(96, 165, 250, 0.30)', nameAr: 'لازورد', nameEn: 'Lapis' },
    ruby:    { color: '#F472B6', soft: 'rgba(244, 114, 182, 0.14)', glow: 'rgba(244, 114, 182, 0.30)', nameAr: 'ياقوت', nameEn: 'Ruby' },
  };

  useEffect(() => {
    const root = document.documentElement;
    root.setAttribute('data-mode', mode);
    const acc = ACCENTS[accentId] || ACCENTS.emerald;
    root.style.setProperty('--accent', acc.color);
    root.style.setProperty('--accent-soft', acc.soft);
    root.style.setProperty('--accent-glow', acc.glow);
    const meta = document.getElementById('meta-theme-color');
    if (meta) {
      meta.setAttribute('content', mode === 'light' ? '#FAFAF9' : mode === 'amoled' ? '#000000' : '#050507');
    }
  }, [mode, accentId]);

  const cycleMode = () => {
    setMode((m) => (m === 'dark' ? 'amoled' : m === 'amoled' ? 'light' : 'dark'));
  };

  const cycleAccent = () => {
    const keys = Object.keys(ACCENTS);
    setAccentId((cur) => keys[(keys.indexOf(cur) + 1) % keys.length]);
  };

  return { mode, setMode, cycleMode, accentId, setAccentId, cycleAccent, accents: ACCENTS };
}
