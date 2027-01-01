import { useEffect, useState } from 'react';

const SCHEDULE = [
  { id: 'fajr',    ar: 'الفجر',  time: '05:31', min: 5 * 60 + 31 },
  { id: 'dhuhr',   ar: 'الظهر',  time: '12:12', min: 12 * 60 + 12 },
  { id: 'asr',     ar: 'العصر',  time: '03:02', min: 15 * 60 + 2 },
  { id: 'maghrib', ar: 'المغرب', time: '05:14', min: 17 * 60 + 14 },
  { id: 'isha',    ar: 'العشاء', time: '06:34', min: 18 * 60 + 34 },
];

function computeState(now, lang) {
  const h = now.getHours();
  const m = String(now.getMinutes()).padStart(2, '0');
  const h12 = String(h % 12 || 12).padStart(2, '0');
  const ampm = lang === 'ar' ? (h < 12 ? 'ص' : 'م') : (h < 12 ? 'AM' : 'PM');

  const nowMin = h * 60 + now.getMinutes();
  const next = SCHEDULE.find((p) => p.min > nowMin) || SCHEDULE[0];
  let diffSec = next.min * 60 - (nowMin * 60 + now.getSeconds());
  if (diffSec < 0) diffSec += 24 * 3600;

  const dh = String(Math.floor(diffSec / 3600)).padStart(2, '0');
  const dm = String(Math.floor((diffSec % 3600) / 60)).padStart(2, '0');
  const ds = String(diffSec % 60).padStart(2, '0');

  const frac = Math.min(0.95, Math.max(0.05, ((h * 60 + now.getMinutes()) % (12 * 60)) / (12 * 60)));
  const x = (1 - frac) * (1 - frac) * 12 + 2 * (1 - frac) * frac * 105 + frac * frac * 198;
  const y = (1 - frac) * (1 - frac) * 30 + 2 * (1 - frac) * frac * -8 + frac * frac * 30;

  return {
    clockStr: `${h12}:${m} ${ampm}`,
    statusClock: `${h12}:${m}`,
    next,
    countdown: `${dh}:${dm}:${ds}`,
    arcX: x,
    arcY: y,
    arcOffset: 205 * (1 - frac),
    schedule: SCHEDULE,
  };
}

export function useLivePrayerClock(lang = 'ar') {
  const [state, setState] = useState(() => computeState(new Date(), lang));

  useEffect(() => {
    setState(computeState(new Date(), lang));
    const id = setInterval(() => {
      setState(computeState(new Date(), lang));
    }, 1000);
    return () => clearInterval(id);
  }, [lang]);

  return state;
}
