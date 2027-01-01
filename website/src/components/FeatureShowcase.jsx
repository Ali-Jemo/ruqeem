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
          <button
            key={v.num}
            type="button"
            className={`mushaf-verse ${selected === i ? 'active' : ''}`}
            onClick={() => setSelected(i)}
          >
            {v.text} <span className="ayah-num">﴿{v.num}﴾</span>
          </button>
        ))}
      </div>
      <div className="tafsir-box">
        <small>{lang === 'ar' ? 'التفسير الميسّر (اضغط أي آية)' : 'Tap any verse for Tafsir'}</small>
        <p>{MUSHAF_VERSES[selected].tafsir}</p>
      </div>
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
          <div key={item.id} className="dua-mini-card">
            <div className="dua-mini-head">
              <strong>{lang === 'ar' ? item.titleAr : item.titleEn}</strong>
              <span>{lang === 'ar' ? item.tagAr : item.tagEn}</span>
            </div>
            <p className="dua-mini-text">{item.excerpt}</p>
          </div>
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
          <span className="audio-badge">
            <Volume2 size={11} /> Mochy DSP · 11 EQ
          </span>
          <strong>{lang === 'ar' ? current.titleAr : current.titleEn}</strong>
          <small>{lang === 'ar' ? current.metaAr : current.metaEn}</small>
          <div className="audio-controls">
            <div className="audio-bar">
              <div className="audio-bar-fill" style={{ width: isPlaying ? '58%' : '32%' }} />
            </div>
            <button
              type="button"
              className="audio-play-btn"
              onClick={() => setIsPlaying((p) => !p)}
              aria-label="Play or pause"
            >
              {isPlaying ? <Pause size={15} /> : <Play size={15} />}
            </button>
          </div>
        </div>
      </div>

      <div className="pscreen-list">
        {AUDIO_TRACKS.map((tr) => (
          <button
            key={tr.id}
            type="button"
            className={`pscreen-row pscreen-row-btn ${tr.id === playingId ? 'is-next' : ''}`}
            onClick={() => {
              setPlayingId(tr.id);
              setIsPlaying(true);
            }}
          >
            <span>{lang === 'ar' ? tr.titleAr : tr.titleEn}</span>
            <strong>{tr.duration}</strong>
          </button>
        ))}
      </div>
    </div>
  );
}

function GlassTasbeehScreen({ lang, onCycleTheme }) {
  const [count, setCount] = useState(33);
  const phrase =
    count < 34
      ? 'الله أكبر'
      : count < 67
      ? 'الحمد لله'
      : 'سبحان الله';

  return (
    <div className="pscreen pscreen-tasbeeh">
      <div className="tasbeeh-top">
        <span>{lang === 'ar' ? 'مسبحة الزهراء (ع)' : 'Tasbeeh Al-Zahra'}</span>
        <button type="button" className="tasbeeh-reset" onClick={() => setCount(0)}>
          <RotateCcw size={13} />
        </button>
      </div>

      <button
        type="button"
        className="tasbeeh-orb"
        onClick={() => setCount((c) => (c >= 100 ? 1 : c + 1))}
      >
        <span className="tasbeeh-phrase">{phrase}</span>
        <strong>{count}</strong>
        <small>{lang === 'ar' ? 'اضغط للتسبيح' : 'Tap to count'}</small>
      </button>

      <button type="button" className="tasbeeh-theme-btn" onClick={onCycleTheme}>
        <Sparkles size={14} />
        <span>{lang === 'ar' ? 'تبديل لوحة ألوان الزجاج السائل v3' : 'Cycle Liquid Glass v3 Palette'}</span>
      </button>
    </div>
  );
}

export default function FeatureShowcase({ t, lang, clock, onCycleTheme }) {
  const [activeIdx, setActiveIdx] = useState(0);
  const tabs = t.showcaseTabs;
  const activeTab = tabs[activeIdx];

  const prev = () => setActiveIdx((i) => (i - 1 + tabs.length) % tabs.length);
  const next = () => setActiveIdx((i) => (i + 1) % tabs.length);

  return (
    <section className="section" id="features">
      <div className="container">
        <div className="section-head-center">
          <h2>{t.showcaseTitle}</h2>
        </div>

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
                  onClick={() => setActiveIdx(idx)}
                >
                  <div className="showcase-tab-head">
                    <span className="showcase-index">0{idx + 1}</span>
                    <h3>{tab.title}</h3>
                  </div>
                  <p>{tab.desc}</p>
                </button>
              );
            })}
          </div>

          <div className="showcase-stage">
            <div className="phone-frame">
              <div className="phone-statusbar">
                <span>{clock.statusClock}</span>
                <div className="phone-notch" />
                <span>120Hz</span>
              </div>

              <div className="phone-viewport">
                <AnimatePresence mode="wait">
                  <motion.div
                    key={activeTab.id}
                    initial={{ opacity: 0, y: 12 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -12 }}
                    transition={{ duration: 0.28, ease: [0.22, 1, 0.36, 1] }}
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

            <div className="showcase-controls">
              <button type="button" className="ctrl-btn" onClick={prev}>
                {lang === 'ar' ? <ChevronRight size={16} /> : <ChevronLeft size={16} />}
                <span>{t.showcasePrev}</span>
              </button>
              <div className="ctrl-dots" aria-hidden="true">
                {tabs.map((tab, idx) => (
                  <span key={tab.id} className={idx === activeIdx ? 'active' : ''} />
                ))}
              </div>
              <button type="button" className="ctrl-btn" onClick={next}>
                <span>{t.showcaseNext}</span>
                {lang === 'ar' ? <ChevronLeft size={16} /> : <ChevronRight size={16} />}
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
