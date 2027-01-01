import { useEffect, useMemo, useState } from 'react';
import { THEMES } from '../data/themes';

function hexToRgba(hex, alpha) {
  const h = hex.replace('#', '');
  const r = parseInt(h.slice(0, 2), 16);
  const g = parseInt(h.slice(2, 4), 16);
  const b = parseInt(h.slice(4, 6), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

export function resolveClockMode(date = new Date()) {
  const hour = date.getHours();
  return hour >= 6 && hour < 18 ? 'light' : 'dark';
}

export function useSmartTheme() {
  const [themeId, setThemeId] = useState('emerald');
  const [modeSelection, setModeSelection] = useState('auto'); // 'auto' | 'light' | 'dark' | 'amoled'
  const [surface, setSurface] = useState('glass'); // 'glass' | 'neumorph' | 'flat'
  const [clockMode, setClockMode] = useState(() => resolveClockMode());

  useEffect(() => {
    const id = setInterval(() => {
      setClockMode(resolveClockMode());
    }, 30_000);
    return () => clearInterval(id);
  }, []);

  const resolvedMode = modeSelection === 'auto' ? clockMode : modeSelection;
  const activeTheme = useMemo(
    () => THEMES.find((t) => t.id === themeId) || THEMES[0],
    [themeId]
  );

  useEffect(() => {
    const root = document.documentElement;
    root.setAttribute('data-theme', themeId);
    root.setAttribute('data-mode', resolvedMode);
    root.setAttribute('data-surface', surface);

    const meta = document.getElementById('meta-theme-color');
    const t = activeTheme;

    if (resolvedMode === 'light') {
      root.style.setProperty('--bg', t.lightBg);
      root.style.setProperty('--surface', '#FAFDFB');
      root.style.setProperty('--surface-2', '#E8EFEA');
      root.style.setProperty('--glass', 'rgba(250, 253, 251, 0.84)');
      root.style.setProperty('--glass-strong', 'rgba(250, 253, 251, 0.95)');
      root.style.setProperty('--text', '#15211D');
      root.style.setProperty('--muted', '#52645D');
      root.style.setProperty('--outline', 'rgba(21, 33, 29, 0.09)');
      root.style.setProperty('--outline-strong', 'rgba(21, 33, 29, 0.16)');
      root.style.setProperty('--specular', 'inset 0 1px 0 rgba(255, 255, 255, 0.82)');
      root.style.setProperty('--accent', t.light);
      root.style.setProperty('--accent-on', '#FFFFFF');
      root.style.setProperty('--accent-soft', hexToRgba(t.light, 0.11));
      root.style.setProperty('--accent-glow', hexToRgba(t.light, 0.26));
      root.style.setProperty('--gold', t.goldLight);
      root.style.setProperty('--shadow-md', '0 12px 32px -10px rgba(13, 35, 27, 0.09)');
      root.style.setProperty('--shadow-lg', '0 32px 84px -16px rgba(13, 35, 27, 0.18)');
      if (meta) meta.setAttribute('content', t.lightBg);
    } else if (resolvedMode === 'amoled') {
      root.style.setProperty('--bg', '#000000');
      root.style.setProperty('--surface', '#101317');
      root.style.setProperty('--surface-2', '#191E25');
      root.style.setProperty('--glass', 'rgba(11, 14, 18, 0.84)');
      root.style.setProperty('--glass-strong', 'rgba(7, 9, 12, 0.94)');
      root.style.setProperty('--text', '#F3F5F7');
      root.style.setProperty('--muted', '#97A2AC');
      root.style.setProperty('--outline', 'rgba(255, 255, 255, 0.085)');
      root.style.setProperty('--outline-strong', 'rgba(255, 255, 255, 0.16)');
      root.style.setProperty('--specular', 'inset 0 1px 0 rgba(255, 255, 255, 0.05)');
      root.style.setProperty('--accent', t.dark);
      root.style.setProperty('--accent-on', t.onDark);
      root.style.setProperty('--accent-soft', hexToRgba(t.dark, 0.14));
      root.style.setProperty('--accent-glow', hexToRgba(t.dark, 0.26));
      root.style.setProperty('--gold', t.gold);
      root.style.setProperty('--shadow-md', '0 14px 36px rgba(0, 0, 0, 0.60)');
      root.style.setProperty('--shadow-lg', '0 36px 90px rgba(0, 0, 0, 0.82)');
      if (meta) meta.setAttribute('content', '#000000');
    } else {
      root.style.setProperty('--bg', t.darkBg);
      root.style.setProperty('--surface', t.darkSurf);
      root.style.setProperty('--surface-2', t.darkSurf2);
      root.style.setProperty('--glass', hexToRgba(t.darkSurf, 0.74));
      root.style.setProperty('--glass-strong', hexToRgba(t.darkBg, 0.90));
      root.style.setProperty('--text', '#F2F5F7');
      root.style.setProperty('--muted', '#98A5AE');
      root.style.setProperty('--outline', 'rgba(255, 255, 255, 0.075)');
      root.style.setProperty('--outline-strong', 'rgba(255, 255, 255, 0.14)');
      root.style.setProperty('--specular', 'inset 0 1px 0 rgba(255, 255, 255, 0.065)');
      root.style.setProperty('--accent', t.dark);
      root.style.setProperty('--accent-on', t.onDark);
      root.style.setProperty('--accent-soft', hexToRgba(t.dark, 0.13));
      root.style.setProperty('--accent-glow', hexToRgba(t.dark, 0.24));
      root.style.setProperty('--gold', t.gold);
      root.style.setProperty('--shadow-md', '0 14px 38px -10px rgba(0, 0, 0, 0.36)');
      root.style.setProperty('--shadow-lg', '0 38px 96px -14px rgba(0, 0, 0, 0.62)');
      if (meta) meta.setAttribute('content', t.darkBg);
    }
  }, [activeTheme, themeId, resolvedMode, surface]);

  const cycleTheme = () => {
    const idx = THEMES.findIndex((t) => t.id === themeId);
    setThemeId(THEMES[(idx + 1) % THEMES.length].id);
  };

  return {
    themeId,
    setThemeId,
    modeSelection,
    setModeSelection,
    resolvedMode,
    surface,
    setSurface,
    activeTheme,
    cycleTheme,
  };
}
