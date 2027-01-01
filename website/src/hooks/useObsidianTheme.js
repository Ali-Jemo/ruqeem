import { useEffect, useState } from 'react';

export const OBSIDIAN_ACCENTS = [
  { id: 'emerald',  color: '#34D399', soft: 'rgba(52, 211, 153, 0.14)',  glow: 'rgba(52, 211, 153, 0.30)',  nameAr: 'زمردي رقيم',    nameEn: 'Emerald' },
  { id: 'gold',     color: '#E5C07B', soft: 'rgba(229, 192, 123, 0.15)', glow: 'rgba(229, 192, 123, 0.30)', nameAr: 'ذهب النجف',     nameEn: 'Najaf Gold' },
  { id: 'sapphire', color: '#60A5FA', soft: 'rgba(96, 165, 250, 0.14)',  glow: 'rgba(96, 165, 250, 0.30)',  nameAr: 'لازورد سومر',   nameEn: 'Sumer Lapis' },
  { id: 'ruby',     color: '#FB7185', soft: 'rgba(251, 113, 133, 0.14)', glow: 'rgba(251, 113, 133, 0.30)', nameAr: 'ياقوت كربلاء',  nameEn: 'Karbala Ruby' },
  { id: 'andalus',  color: '#2DD4BF', soft: 'rgba(45, 212, 191, 0.14)',  glow: 'rgba(45, 212, 191, 0.30)',  nameAr: 'فيروز الأندلس', nameEn: 'Andalus' },
  { id: 'amethyst', color: '#C084FC', soft: 'rgba(192, 132, 252, 0.14)', glow: 'rgba(192, 132, 252, 0.30)', nameAr: 'جمشت ليلي',     nameEn: 'Amethyst' },
];

export function useObsidianTheme() {
  const [mode, setMode] = useState('dark'); // 'dark' | 'amoled' | 'light'
  const [accentId, setAccentId] = useState('emerald');

  const activeAccent =
    OBSIDIAN_ACCENTS.find((a) => a.id === accentId) || OBSIDIAN_ACCENTS[0];

  useEffect(() => {
    const root = document.documentElement;
    root.setAttribute('data-mode', mode);
    root.style.setProperty('--accent', activeAccent.color);
    root.style.setProperty('--accent-soft', activeAccent.soft);
    root.style.setProperty('--accent-glow', activeAccent.glow);
    const meta = document.getElementById('meta-theme-color');
    if (meta) {
      meta.setAttribute(
        'content',
        mode === 'light' ? '#FAFAF9' : mode === 'amoled' ? '#000000' : '#050507'
      );
    }
  }, [mode, activeAccent]);

  const cycleMode = () => {
    setMode((m) => (m === 'dark' ? 'amoled' : m === 'amoled' ? 'light' : 'dark'));
  };

  const cycleAccent = () => {
    const idx = OBSIDIAN_ACCENTS.findIndex((a) => a.id === accentId);
    setAccentId(OBSIDIAN_ACCENTS[(idx + 1) % OBSIDIAN_ACCENTS.length].id);
  };

  return {
    mode,
    setMode,
    cycleMode,
    accentId,
    setAccentId,
    cycleAccent,
    activeAccent,
    accents: OBSIDIAN_ACCENTS,
  };
}
