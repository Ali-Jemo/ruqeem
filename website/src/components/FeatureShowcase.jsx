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
import { AUDIO_TRACKS, DUAS_PREVIEW, MUSHAF_VERSES } from '../data/content';

function PrayerScreen({ clock, lang }) {
  return (
    <div className="pscreen">
      <div className="pscreen-hero" style={{ backgroundImage: `url(${APP_ASSETS.sanctuary})` }}>
        <div className="pscreen-hero-scrim" />
        <div className="pscreen-hero-body">
          <span className="pscreen-kicker">
            <Compass size={12} /> {lang === 'ar' ? 'كربلاء المقدسة · بدون إنترنت' : 'Karbala · Offline'}
          </span>
          <div className="pscreen-next-row">
            <div>
              <small>{lang === 'ar' ? 'الصلاة القادمة' : 'Next Prayer'}</small>
              <strong>{clock.next.ar}</strong>
            </div>
            <div className="pscreen-countdown">{clock.countdown}</div>
          </div>
          <svg className="pscreen-arc" viewBox="0 0 210 38" aria-hidden="true">
            <path d="M12 30 Q105 -8 198 30" fill="none" stroke="rgba(255,255,255,0.22)" strokeWidth="2" />
            <path
              d="M12 30 Q105 -8 198 30"
              fill="none"
              stroke="var(--gold)"
              strokeWidth="2.5"
              strokeDasharray="205"
              strokeDashoffset={clock.arcOffset}
              strokeLinecap="round"
            />
            <circle cx={clock.arcX} cy={clock.arcY} r="4.5" fill="var(--gold)" />
          </svg>
        </div>
      </div>

      <div className="pscreen-list">
        {clock.schedule.map((item) => {
          const active = item.id === clock.next.id;
          return (
            <div key={item.id} className={`pscreen-row ${active ? 'is-next' : ''}`}>
              <span>{item.ar}</span>
              <strong>{item.time}</strong>
            </div>
          );
        })}
      </div>
    </div>
  );
}

function MushafScreen({ lang }) {
  const [selected, setSelected] = useState(1);
  return (
    <div className="pscreen pscreen-mushaf">
      <div className="pscreen-top-pill">
        <span>{lang === 'ar' ? 'سورة الفاتحة · صفحة ١' : 'Al-Fatihah · Page 1'}</span>
        <span>604 {lang === 'ar' ? 'ص' : 'p'}</span>
      </div>
      <div className="mushaf-verses">
        {MUSHAF_VERSES.map((v, i) => (
          <motion.button
            key={v.num}
            type="button"
            whileTap={{ scale: 0.985 }}
            className={`mushaf-verse ${selected === i ? 'active' : ''}`}
            onClick={() => setSelected(i)}
          >
            {v.text} <span className="ayah-num">﴿{v.num}﴾</span>
          </motion.button>
        ))}
      </div>
      <AnimatePresence mode="wait">
        <motion.div
          key={selected}
          initial={{ opacity: 0, y: 6 }}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -4 }}
          transition={{ duration: 0.2 }}
          className="tafsir-box"
        >
          <small>{lang === 'ar' ? 'التفسير الميسّر (اضغط أي آية)' : 'Tap any verse for Tafsir'}</small>
          <p>{MUSHAF_VERSES[selected].tafsir}</p>
        </motion.div>
      </AnimatePresence>
    </div>
  );
}

function LibraryScreen({ lang }) {
  const [query, setQuery] = useState('');
  const filtered = DUAS_PREVIEW.filter((d) =>
    (d.titleAr + d.titleEn + d.tagAr).toLowerCase().includes(query.trim().toLowerCase())
  );

  return (
    <div className="pscreen">
      <div className="pscreen-search">
        <Search size={13} />
        <input
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder={lang === 'ar' ? 'ابحث في 228 دعاء و470 حكمة...' : 'Search 228 duas & 470 Hikam...'}
        />
      </div>
      <div className="pscreen-duas">
        {filtered.map((item) => (
          <motion.div
            key={item.id}
            layout
            initial={{ opacity: 0, y: 8 }}
            animate={{ opacity: 1, y: 0 }}
            className="dua-mini-card"
          >
            <div className="dua-mini-head">
              <strong>{lang === 'ar' ? item.titleAr : item.titleEn}</strong>
              <span>{lang === 'ar' ? item.tagAr : item.tagEn}</span>
            </div>
            <p className="dua-mini-text">{item.excerpt}</p>
          </motion.div>
        ))}
      </div>
    </div>
  );
}

function AudioScreen({ lang }) {
  const [playingId, setPlayingId] = useState('t1');
  const [isPlaying, setIsPlaying] = useState(true);
  const current = AUDIO_TRACKS.find((x) => x.id === playingId) || AUDIO_TRACKS[0];

  return (
    <div className="pscreen">
      <div className="audio-stage" style={{ backgroundImage: `url(${APP_ASSETS.najaf})` }}>
        <div className="audio-stage-blur" />
        <div className="audio-stage-content">
          <div className="audio-top-row">
            <span className="audio-badge">
              <Volume2 size={11} /> Mochy DSP · 11 EQ
            </span>
            <div className={`eq-bars ${isPlaying ? 'is-playing' : ''}`} aria-hidden="true">
              <span /><span /><span /><span />
            </div>
          </div>
          <strong>{lang === 'ar' ? current.titleAr : current.titleEn}</strong>
          <small>{lang === 'ar' ? current.metaAr : current.metaEn}</small>
          <div className="audio-controls">
            <div className="audio-bar">
              <div className="audio-bar-fill" style={{ width: isPlaying ? '64%' : '32%' }} />
            </div>
            <motion.button
              whileTap={{ scale: 0.9 }}
              type="button"
              className="audio-play-btn"
              onClick={() => setIsPlaying((p) => !p)}
              aria-label="Play or pause"
            >
              {isPlaying ? <Pause size={15} /> : <Play size={15} />}
            </motion.button>
          </div>
        </div>
      </div>

      <div className="pscreen-list">
        {AUDIO_TRACKS.map((tr) => (
          <motion.button
            key={tr.id}
            whileTap={{ scale: 0.98 }}
            type="button"
            className={`pscreen-row pscreen-row-btn ${tr.id === playingId ? 'is-next' : ''}`}
            onClick={() => {
              setPlayingId(tr.id);
              setIsPlaying(true);
            }}
          >
            <span>{lang === 'ar' ? tr.titleAr : tr.titleEn}</span>
            <strong>{tr.duration}</strong>
          </motion.button>
        ))}
      </div>
    </div>
  );
}

function GlassTasbeehScreen({ lang, onCycleTheme }) {
  const [count, setCount] = useState(33);
  const [rippleKey, setRippleKey] = useState(0);
  const phrase =
    count < 34 ? 'الله أكبر' : count < 67 ? 'الحمد لله' : 'سبحان الله';

  const handleTap = () => {
    setCount((c) => (c >= 100 ? 1 : c + 1));
    setRippleKey((k) => k + 1);
  };

  return (
    <div className="pscreen pscreen-tasbeeh">
      <div className="tasbeeh-top">
        <span>{lang === 'ar' ? 'مسبحة الزهراء (ع)' : 'Tasbeeh Al-Zahra'}</span>
        <motion.button
          whileTap={{ rotate: -180, scale: 0.9 }}
          type="button"
          className="tasbeeh-reset"
          onClick={() => setCount(0)}
        >
          <RotateCcw size={13} />
        </motion.button>
      </div>

      <div className="tasbeeh-orb-wrap">
        <AnimatePresence>
          {rippleKey > 0 && (
            <motion.span
              key={rippleKey}
              className="tasbeeh-ripple"
              initial={{ scale: 0.85, opacity: 0.65 }}
              animate={{ scale: 1.32, opacity: 0 }}
              exit={{ opacity: 0 }}
              transition={{ duration: 0.55, ease: 'easeOut' }}
            />
          )}
        </AnimatePresence>
        <motion.button
          whileHover={{ scale: 1.03 }}
          whileTap={{ scale: 0.93 }}
          transition={{ type: 'spring', stiffness: 450, damping: 22 }}
          type="button"
          className="tasbeeh-orb"
          onClick={handleTap}
        >
          <span className="tasbeeh-phrase">{phrase}</span>
          <motion.strong
            key={count}
            initial={{ scale: 1.18, opacity: 0.6 }}
            animate={{ scale: 1, opacity: 1 }}
            transition={{ duration: 0.18 }}
          >
            {count}
          </motion.strong>
          <small>{lang === 'ar' ? 'اضغط للتسبيح' : 'Tap to count'}</small>
        </motion.button>
      </div>

      <motion.button
        whileTap={{ scale: 0.97 }}
        type="button"
        className="tasbeeh-theme-btn"
        onClick={onCycleTheme}
      >
        <Sparkles size={14} />
        <span>{lang === 'ar' ? 'تبديل لوحة ألوان الزجاج السائل v3' : 'Cycle Liquid Glass v3 Palette'}</span>
      </motion.button>
    </div>
  );
}

export default function FeatureShowcase({ t, lang, clock, onCycleTheme }) {
  const [activeIdx, setActiveIdx] = useState(0);
  const [direction, setDirection] = useState(1);
  const tabs = t.showcaseTabs;
  const activeTab = tabs[activeIdx];

  const selectTab = (idx) => {
    setDirection(idx >= activeIdx ? 1 : -1);
    setActiveIdx(idx);
  };
  const prev = () => {
    setDirection(-1);
    setActiveIdx((i) => (i - 1 + tabs.length) % tabs.length);
  };
  const next = () => {
    setDirection(1);
    setActiveIdx((i) => (i + 1) % tabs.length);
  };

  return (
    <section className="section" id="features">
      <div className="container">
        <motion.div
          className="section-head-center"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
        >
          <h2>{t.showcaseTitle}</h2>
        </motion.div>

        <div className="showcase-grid">
          <div className="showcase-tabs" role="tablist">
            {tabs.map((tab, idx) => {
              const isSelected = idx === activeIdx;
              return (
                <button
                  key={tab.id}
                  type="button"
                  role="tab"
                  aria-selected={isSelected}
                  className={`showcase-tab ${isSelected ? 'is-active' : ''}`}
                  onClick={() => selectTab(idx)}
                >
                  {isSelected && (
                    <motion.div
                      layoutId="showcase-active-bg"
                      className="showcase-tab-bg"
                      transition={{ type: 'spring', stiffness: 360, damping: 32 }}
                    />
                  )}
                  <div className="showcase-tab-inner">
                    <div className="showcase-tab-head">
                      <span className="showcase-index">0{idx + 1}</span>
                      <h3>{tab.title}</h3>
                    </div>
                    <p>{tab.desc}</p>
                  </div>
                </button>
              );
            })}
          </div>

          <motion.div
            className="showcase-stage"
            initial={{ opacity: 0, y: 24 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.65, ease: [0.16, 1, 0.3, 1] }}
          >
            <div className="phone-glow-stage">
              <div className="phone-frame">
                <div className="phone-statusbar">
                  <span>{clock.statusClock}</span>
                  <div className="phone-notch" />
                  <span>120Hz</span>
                </div>

                <div className="phone-viewport">
                  <AnimatePresence mode="wait" custom={direction}>
                    <motion.div
                      key={activeTab.id}
                      custom={direction}
                      initial={{ opacity: 0, y: direction * 18, scale: 0.98 }}
                      animate={{ opacity: 1, y: 0, scale: 1 }}
                      exit={{ opacity: 0, y: direction * -16, scale: 0.98 }}
                      transition={{ duration: 0.32, ease: [0.16, 1, 0.3, 1] }}
                      className="phone-motion-wrap"
                    >
                      {activeTab.id === 'prayer' && <PrayerScreen clock={clock} lang={lang} />}
                      {activeTab.id === 'mushaf' && <MushafScreen lang={lang} />}
                      {activeTab.id === 'library' && <LibraryScreen lang={lang} />}
                      {activeTab.id === 'audio' && <AudioScreen lang={lang} />}
                      {activeTab.id === 'glass' && (
                        <GlassTasbeehScreen lang={lang} onCycleTheme={onCycleTheme} />
                      )}
                    </motion.div>
                  </AnimatePresence>
                </div>
              </div>
            </div>

            <div className="showcase-controls">
              <motion.button whileTap={{ scale: 0.94 }} type="button" className="ctrl-btn" onClick={prev}>
                {lang === 'ar' ? <ChevronRight size={16} /> : <ChevronLeft size={16} />}
                <span>{t.showcasePrev}</span>
              </motion.button>
              <div className="ctrl-dots" aria-hidden="true">
                {tabs.map((tab, idx) => (
                  <button
                    key={tab.id}
                    type="button"
                    aria-label={tab.title}
                    className={idx === activeIdx ? 'active' : ''}
                    onClick={() => selectTab(idx)}
                  />
                ))}
              </div>
              <motion.button whileTap={{ scale: 0.94 }} type="button" className="ctrl-btn" onClick={next}>
                <span>{t.showcaseNext}</span>
                {lang === 'ar' ? <ChevronLeft size={16} /> : <ChevronRight size={16} />}
              </motion.button>
            </div>
          </motion.div>
        </div>
      </div>
    </section>
  );
}
