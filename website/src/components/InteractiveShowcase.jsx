import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import {
  ChevronLeft,
  ChevronRight,
  Compass,
  Pause,
  Play,
  RotateCcw,
  Search,
  Sparkles,
  Volume2,
} from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { DUAS_PREVIEW, EQ_PRESETS, MUSHAF_VERSES } from '../data/content';

function ChapterScreen({ id, clock, lang, onCycleAccent }) {
  const [verseIdx, setVerseIdx] = useState(1);
  const [query, setQuery] = useState('');
  const [eqIdx, setEqIdx] = useState(0);
  const [playing, setPlaying] = useState(true);
  const [count, setCount] = useState(33);
  const [ripple, setRipple] = useState(0);

  if (id === 'prayer') {
    return (
      <div className="ch-screen">
        <div className="ch-art-banner" style={{ backgroundImage: `url(${APP_ASSETS.sanctuary})` }}>
          <div className="ch-art-scrim" />
          <div className="ch-art-inner">
            <span className="ch-pill"><Compass size={11} /> 7,239 {lang === 'ar' ? 'مدينة' : 'cities'}</span>
            <div className="ch-banner-row">
              <strong>{clock.next.ar}</strong>
              <span className="ob-mono ch-gold">{clock.countdown}</span>
            </div>
          </div>
        </div>
        <div className="ch-rows">
          {clock.schedule.map((p) => (
            <div key={p.id} className={`ch-row ${p.id === clock.next.id ? 'is-hi' : ''}`}>
              <span>{p.ar}</span>
              <strong className="ob-mono">{p.time}</strong>
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (id === 'mushaf') {
    return (
      <div className="ch-screen">
        <div className="ch-bar-meta">
          <span>{lang === 'ar' ? 'سورة الفاتحة' : 'Al-Fatihah'}</span>
          <span className="ob-mono">1 / 604</span>
        </div>
        <div className="ch-verses">
          {MUSHAF_VERSES.map((v, idx) => (
            <button
              key={v.num}
              type="button"
              className={`ch-verse ${verseIdx === idx ? 'is-hi' : ''}`}
              onClick={() => setVerseIdx(idx)}
            >
              {v.text} <em className="ch-gold">﴿{v.num}﴾</em>
            </button>
          ))}
        </div>
        <div className="ch-tafsir">
          <small>{lang === 'ar' ? 'التفسير الميسّر' : 'Tafsir'}</small>
          <p>{MUSHAF_VERSES[verseIdx].tafsir}</p>
        </div>
      </div>
    );
  }

  if (id === 'library') {
    const items = DUAS_PREVIEW.filter((d) =>
      (d.titleAr + d.titleEn + d.tagAr).toLowerCase().includes(query.trim().toLowerCase())
    );
    return (
      <div className="ch-screen">
        <div className="ch-search">
          <Search size={13} />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={lang === 'ar' ? 'بحث في 228 دعاء و470 حكمة...' : 'Search 228 duas...'}
          />
        </div>
        <div className="ch-duas">
          {items.map((d) => (
            <div key={d.id} className="ch-dua-card">
              <div className="ch-dua-top">
                <strong>{lang === 'ar' ? d.titleAr : d.titleEn}</strong>
                <span>{lang === 'ar' ? d.tagAr : d.tagEn}</span>
              </div>
              <p>{d.excerpt}</p>
            </div>
          ))}
        </div>
      </div>
    );
  }

  if (id === 'audio') {
    const preset = EQ_PRESETS[eqIdx];
    return (
      <div className="ch-screen">
        <div className="ch-art-banner" style={{ backgroundImage: `url(${APP_ASSETS.najaf})` }}>
          <div className="ch-art-scrim ch-blur-scrim" />
          <div className="ch-art-inner">
            <div className="ch-banner-row">
              <span className="ch-pill"><Volume2 size={11} /> Mochy DSP</span>
              <motion.button
                whileTap={{ scale: 0.9 }}
                type="button"
                className="ch-play-fab"
                onClick={() => setPlaying((p) => !p)}
              >
                {playing ? <Pause size={13} /> : <Play size={13} />}
              </motion.button>
            </div>
            <strong style={{ fontSize: '0.95rem', marginTop: '0.45rem', display: 'block' }}>
              {lang === 'ar' ? 'سورة الرحمن — عبد الباسط' : 'Surah Ar-Rahman'}
            </strong>
          </div>
        </div>

        <div className="ch-eq-box">
          <div className="ch-eq-tabs">
            {EQ_PRESETS.map((p, idx) => (
              <button
                key={p.id}
                type="button"
                className={idx === eqIdx ? 'is-hi' : ''}
                onClick={() => setEqIdx(idx)}
              >
                {lang === 'ar' ? p.labelAr : p.labelEn}
              </button>
            ))}
          </div>
          <svg viewBox="0 0 380 80" className="ch-eq-svg" aria-hidden="true">
            <defs>
              <linearGradient id="eqFill" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stopColor="var(--accent)" stopOpacity="0.35" />
                <stop offset="100%" stopColor="var(--accent)" stopOpacity="0" />
              </linearGradient>
            </defs>
            <motion.path
              d={`${preset.path} L 380 80 L 0 80 Z`}
              fill="url(#eqFill)"
              animate={{ d: `${preset.path} L 380 80 L 0 80 Z` }}
              transition={{ duration: 0.45, ease: [0.16, 1, 0.3, 1] }}
            />
            <motion.path
              d={preset.path}
              fill="none"
              stroke="var(--accent)"
              strokeWidth="2.5"
              animate={{ d: preset.path }}
              transition={{ duration: 0.45, ease: [0.16, 1, 0.3, 1] }}
            />
          </svg>
        </div>
      </div>
    );
  }

  return (
    <div className="ch-screen ch-tasbeeh">
      <div className="ch-bar-meta">
        <span>{lang === 'ar' ? 'مسبحة الزهراء (ع)' : 'Tasbeeh Al-Zahra'}</span>
        <button type="button" onClick={() => setCount(0)} aria-label="Reset">
          <RotateCcw size={13} />
        </button>
      </div>
      <div className="ch-orb-wrap">
        <AnimatePresence>
          {ripple > 0 && (
            <motion.span
              key={ripple}
              className="ch-ripple"
              initial={{ scale: 0.85, opacity: 0.65 }}
              animate={{ scale: 1.4, opacity: 0 }}
              transition={{ duration: 0.55 }}
            />
          )}
        </AnimatePresence>
        <motion.button
          whileTap={{ scale: 0.92 }}
          type="button"
          className="ch-orb"
          onClick={() => {
            setCount((c) => (c >= 100 ? 1 : c + 1));
            setRipple((r) => r + 1);
          }}
        >
          <span className="ch-orb-phrase">
            {count < 34 ? 'الله أكبر' : count < 67 ? 'الحمد لله' : 'سبحان الله'}
          </span>
          <strong className="ob-mono">{count}</strong>
        </motion.button>
      </div>
      <button type="button" className="ch-accent-btn" onClick={onCycleAccent}>
        <Sparkles size={13} />
        <span>{lang === 'ar' ? 'تغيير لون الإضاءة الفوري' : 'Cycle Accent Glow'}</span>
      </button>
    </div>
  );
}

export default function InteractiveShowcase({ t, lang, clock, onCycleAccent }) {
  const [idx, setIdx] = useState(0);
  const chapters = t.chapters;
  const active = chapters[idx];

  const prev = () => setIdx((i) => (i - 1 + chapters.length) % chapters.length);
  const next = () => setIdx((i) => (i + 1) % chapters.length);

  return (
    <section className="ob-section" id="features">
      <div className="ob-container">
        <motion.div
          className="ob-sec-head"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.65, ease: [0.16, 1, 0.3, 1] }}
        >
          <span className="ob-kicker">{t.showcaseKicker}</span>
          <h2>{t.showcaseTitle}</h2>
        </motion.div>

        <div className="ob-showcase-grid">
          <div className="ob-chapter-list" role="tablist">
            {chapters.map((ch, i) => {
              const isSelected = i === idx;
              return (
                <button
                  key={ch.id}
                  type="button"
                  role="tab"
                  aria-selected={isSelected}
                  className={`ob-chapter ${isSelected ? 'is-active' : ''}`}
                  onClick={() => setIdx(i)}
                >
                  {isSelected && (
                    <motion.span
                      layoutId="chapter-rail"
                      className="ob-chapter-rail"
                      transition={{ type: 'spring', stiffness: 400, damping: 32 }}
                    />
                  )}
                  <div className="ob-chapter-top">
                    <span className="ob-mono ob-ch-num">0{i + 1}</span>
                    <h3>{ch.title}</h3>
                  </div>
                  <p>{ch.desc}</p>
                </button>
              );
            })}
          </div>

          <div className="ob-showcase-device-col">
            <div className="ob-device-shell">
              <div className="ob-status-bar ob-status-compact">
                <span className="ob-mono">{clock.statusClock}</span>
                <div className="ob-punchhole" />
                <span className="ob-mono">120Hz</span>
              </div>
              <div className="ob-device-viewport">
                <AnimatePresence mode="wait">
                  <motion.div
                    key={active.id}
                    initial={{ opacity: 0, y: 14, filter: 'blur(4px)' }}
                    animate={{ opacity: 1, y: 0, filter: 'blur(0px)' }}
                    exit={{ opacity: 0, y: -12, filter: 'blur(4px)' }}
                    transition={{ duration: 0.3, ease: [0.16, 1, 0.3, 1] }}
                    style={{ height: '100%' }}
                  >
                    <ChapterScreen
                      id={active.id}
                      clock={clock}
                      lang={lang}
                      onCycleAccent={onCycleAccent}
                    />
                  </motion.div>
                </AnimatePresence>
              </div>
            </div>

            <div className="ob-stage-nav">
              <button type="button" className="ob-chip-btn" onClick={prev}>
                {lang === 'ar' ? <ChevronRight size={15} /> : <ChevronLeft size={15} />}
                <span>{t.prev}</span>
              </button>
              <span className="ob-mono ob-stage-counter">0{idx + 1} / 0{chapters.length}</span>
              <button type="button" className="ob-chip-btn" onClick={next}>
                <span>{t.next}</span>
                {lang === 'ar' ? <ChevronLeft size={15} /> : <ChevronRight size={15} />}
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
