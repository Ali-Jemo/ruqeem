import { useMemo, useState } from 'react';
import { AnimatePresence, motion, useMotionValue, useSpring, useTransform } from 'framer-motion';
import { BookOpen, Home, LayoutGrid, Music, Pause, Play, Sparkles } from 'lucide-react';
import { APP_ASSETS } from '../data/assets';
import { DUAS_PREVIEW, MUSHAF_VERSES } from '../data/content';

const BACKDROPS = [APP_ASSETS.sanctuary, APP_ASSETS.najaf, APP_ASSETS.abbas];
const ZAHRA_STAGES = [
  { label: 'الله أكبر', max: 34 },
  { label: 'الحمد لله', max: 33 },
  { label: 'سبحان الله', max: 33 },
];
const DSP_PRESETS = [
  { id: 'quran', label: 'تلاوة خاشعة', note: 'صافي وعميق — تعزيز الترددات الدافئة' },
  { id: 'radio', label: 'بث إذاعي صافي', note: 'عزل صدى متوازن — وضوح الصوت البشري' },
  { id: 'majlis', label: 'حسينية وعزاء', note: 'اتساع مكاني BS2B مع Reverb ناعم' },
  { id: 'bypass', label: 'تجاوز A/B', note: 'تجاوز فوري للـ DSP للمقارنة المباشرة' },
];

function normalizeArabic(s) {
  return (s || '')
    .replace(/[\u064B-\u065F\u0670]/g, '')
    .replace(/[أإآ]/g, 'ا')
    .replace(/ة/g, 'ه')
    .toLowerCase();
}

export default function InteractivePhone({ clock, onCycleTheme, hintText }) {
  const [tab, setTab] = useState('home');
  const [bgIndex, setBgIndex] = useState(0);
  const [paper, setPaper] = useState('madinah');
  const [verseIdx, setVerseIdx] = useState(0);
  const [duaQuery, setDuaQuery] = useState('');
  const [playing, setPlaying] = useState(false);
  const [dspIdx, setDspIdx] = useState(0);
  const [tasbeeh, setTasbeeh] = useState({ stage: 0, count: 0 });

  // Smooth spring 3D tilt
  const mx = useMotionValue(0);
  const my = useMotionValue(0);
  const rotateY = useSpring(useTransform(mx, [-0.5, 0.5], [-6, 6]), { stiffness: 160, damping: 22 });
  const rotateX = useSpring(useTransform(my, [-0.5, 0.5], [5, -5]), { stiffness: 160, damping: 22 });

  const handleMove = (e) => {
    const rect = e.currentTarget.getBoundingClientRect();
    mx.set((e.clientX - rect.left) / rect.width - 0.5);
    my.set((e.clientY - rect.top) / rect.height - 0.5);
  };
  const handleLeave = () => {
    mx.set(0);
    my.set(0);
  };

  const filteredDuas = useMemo(() => {
    const q = normalizeArabic(duaQuery);
    if (!q) return DUAS_PREVIEW;
    return DUAS_PREVIEW.filter((d) =>
      normalizeArabic(`${d.title} ${d.tag} ${d.excerpt}`).includes(q)
    );
  }, [duaQuery]);

  const handleTasbeehTap = () => {
    setTasbeeh((prev) => {
      const nextCount = prev.count + 1;
      if (nextCount > ZAHRA_STAGES[prev.stage].max) {
        return { stage: (prev.stage + 1) % ZAHRA_STAGES.length, count: 1 };
      }
      return { ...prev, count: nextCount };
    });
  };

  const currentStage = ZAHRA_STAGES[tasbeeh.stage];

  return (
    <div
      className="phone-stage"
      onPointerMove={handleMove}
      onPointerLeave={handleLeave}
    >
      <motion.div
        className="phone-wrap"
        style={{ rotateX, rotateY }}
        animate={{ y: [0, -6, 0] }}
        transition={{ duration: 6.5, repeat: Infinity, ease: 'easeInOut' }}
      >
        <div className="hw-btn hw-vol-up" aria-hidden="true" />
        <div className="hw-btn hw-vol-dn" aria-hidden="true" />
        <div className="hw-btn hw-power" aria-hidden="true" />

        <div className="phone-frame" aria-label="معاينة تفاعلية لتصميم تطبيق رقيم">
          <div className="phone-screen">
            <div className="phone-status">
              <span>{clock.statusClock}</span>
              <div className="phone-notch">
                <div className="phone-lens" />
              </div>
              <span>5G · 94%</span>
            </div>

            <div className="phone-body">
              <AnimatePresence mode="wait">
                {tab === 'home' && (
                  <motion.div
                    key="home"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -6 }}
                    transition={{ duration: 0.22 }}
                  >
                    <div className="p-hero-card">
                      <img src={BACKDROPS[bgIndex]} alt="خلفية الحرم في رقيم" />
                      <div className="p-hero-top">
                        <span className="p-chip">كربلاء · ١٢ رجب ١٤٤٨</span>
                        <button
                          type="button"
                          className="p-chip p-chip-btn"
                          onClick={() => setBgIndex((i) => (i + 1) % BACKDROPS.length)}
                        >
                          تبديل الخلفية
                        </button>
                      </div>

                      <div className="p-arc-wrap" aria-hidden="true">
                        <svg width="210" height="34" viewBox="0 0 210 34" fill="none">
                          <path
                            d="M12 30 Q105 -8 198 30"
                            stroke="rgba(255,255,255,0.22)"
                            strokeWidth="1.6"
                            strokeDasharray="3 4"
                          />
                          <path
                            d="M12 30 Q105 -8 198 30"
                            stroke="#E8CC84"
                            strokeWidth="2"
                            strokeLinecap="round"
                            strokeDasharray="205"
                            strokeDashoffset={clock.arcOffset.toFixed(1)}
                          />
                          <circle
                            cx={clock.arcX.toFixed(1)}
                            cy={clock.arcY.toFixed(1)}
                            r="4.5"
                            fill="#E8CC84"
                          />
                        </svg>
                      </div>

                      <div className="p-hero-bottom">
                        <div>
                          <div className="p-countdown">الصلاة القادمة</div>
                          <div className="p-prayer-name">{clock.next.ar}</div>
                        </div>
                        <div style={{ textAlign: 'end' }}>
                          <div className="p-prayer-time">{clock.next.time}</div>
                          <div className="p-countdown">متبقي {clock.countdown}</div>
                        </div>
                      </div>
                    </div>

                    <div className="p-prayers-strip">
                      {clock.schedule.map((p) => (
                        <div
                          key={p.id}
                          className={`p-prayer-pill ${clock.next.id === p.id ? 'next' : ''}`}
                        >
                          {p.ar}
                          <strong>{p.time}</strong>
                        </div>
                      ))}
                    </div>

                    <div className="p-ayah-card">
                      <div className="p-card-label">
                        <span>آية اليوم</span>
                        <span>المطففين · ٢٦</span>
                      </div>
                      <div className="p-ayah-text">﴿ وَفِي ذَٰلِكَ فَلْيَتَنَافَسِ الْمُتَنَافِسُونَ ﴾</div>
                      <div className="p-ayah-ref">الرسم العثماني · التفسير الميسّر دون إنترنت</div>
                    </div>

                    <div className="p-quick-grid">
                      <button type="button" className="p-quick-card" onClick={handleTasbeehTap}>
                        <div className="q-title">
                          <span>مسبحة الزهراء</span>
                          <span className="tasbeeh-num">
                            {tasbeeh.count} / {currentStage.max}
                          </span>
                        </div>
                        <div className="q-sub">{currentStage.label} · اضغط للتسبيح</div>
                      </button>

                      <button type="button" className="p-quick-card" onClick={() => setTab('sections')}>
                        <div className="q-title">الأقسام (25 قسماً)</div>
                        <div className="q-sub">تصميم Sanctuary Bento</div>
                      </button>

                      <button type="button" className="p-quick-card" onClick={() => setTab('audio')}>
                        <div className="q-title">استوديو Mochy</div>
                        <div className="q-sub">معالج DSP و11 إعداد EQ</div>
                      </button>

                      <button type="button" className="p-quick-card" onClick={onCycleTheme}>
                        <div className="q-title">تبديل الثيم فوراً</div>
                        <div className="q-sub">12 ثيماً + AMOLED</div>
                      </button>
                    </div>
                  </motion.div>
                )}

                {tab === 'sections' && (
                  <motion.div
                    key="sections"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -6 }}
                    transition={{ duration: 0.22 }}
                  >
                    <div className="p-bento-hero">
                      <img src={APP_ASSETS.quran} alt="المصحف الشريف" />
                      <div className="pbh-in">
                        <span style={{ fontSize: '0.64rem', color: '#E6CC87', fontWeight: 800 }}>
                          ١١٤ سورة • ٦٠٤ صفحات
                        </span>
                        <div
                          style={{
                            fontFamily: 'var(--font-display)',
                            fontSize: '1.2rem',
                            fontWeight: 700,
                            margin: '3px 0',
                          }}
                        >
                          المصحف الشريف والتفسير
                        </div>
                        <button
                          type="button"
                          onClick={() => setTab('quran')}
                          style={{
                            marginTop: 6,
                            border: 'none',
                            borderRadius: 999,
                            background: '#D9BC72',
                            color: '#072B20',
                            fontFamily: 'var(--font-ui)',
                            fontSize: '0.68rem',
                            fontWeight: 800,
                            padding: '4px 11px',
                            cursor: 'pointer',
                          }}
                        >
                          فتح المصحف
                        </button>
                      </div>
                    </div>

                    <div className="p-bento-duo">
                      <button type="button" className="p-bento-tile" onClick={() => setTab('audio')}>
                        <img src={APP_ASSETS.sanctuary} alt="استوديو الصوتيات" />
                        <div style={{ position: 'relative', zIndex: 2 }}>
                          <strong style={{ fontFamily: 'var(--font-display)', fontSize: '0.96rem', display: 'block' }}>
                            استوديو الصوت
                          </strong>
                          <span style={{ fontSize: '0.62rem', opacity: 0.86 }}>٥٧٠ تلاوة وEQ</span>
                        </div>
                      </button>

                      <button type="button" className="p-bento-tile" onClick={() => setTab('duas')}>
                        <img src={APP_ASSETS.abbas} alt="الزيارات" />
                        <div style={{ position: 'relative', zIndex: 2 }}>
                          <strong style={{ fontFamily: 'var(--font-display)', fontSize: '0.96rem', display: 'block' }}>
                            الزيارات
                          </strong>
                          <span style={{ fontSize: '0.62rem', opacity: 0.86 }}>٤٩ زيارة كاملة</span>
                        </div>
                      </button>
                    </div>

                    <button
                      type="button"
                      className="p-bento-tile"
                      style={{ height: 82 }}
                      onClick={() => setTab('duas')}
                    >
                      <img src={APP_ASSETS.arbaeen} alt="دليل الأربعين" />
                      <div style={{ position: 'relative', zIndex: 2 }}>
                        <span style={{ fontSize: '0.62rem', color: '#E6CC87', fontWeight: 800 }}>
                          طريق يا حسين
                        </span>
                        <strong style={{ fontFamily: 'var(--font-display)', fontSize: '1rem', display: 'block' }}>
                          دليل الزائر والأربعين (١٨ مزاراً)
                        </strong>
                      </div>
                    </button>
                  </motion.div>
                )}

                {tab === 'audio' && (
                  <motion.div
                    key="audio"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -6 }}
                    transition={{ duration: 0.22 }}
                  >
                    <div className={`mochy-card ${playing ? 'playing' : ''}`}>
                      <div
                        className="mochy-blur"
                        style={{ backgroundImage: `url("${APP_ASSETS.najaf}")` }}
                      />
                      <div className="mochy-inner">
                        <img className="mochy-cover" src={APP_ASSETS.najaf} alt="غلاف الصوتية" />
                        <div style={{ fontSize: '0.92rem', fontWeight: 800 }}>تلاوة خاشعة — سورة الرحمن</div>
                        <div style={{ fontSize: '0.72rem', opacity: 0.82 }}>استوديو رقيم · Mochy DSP</div>
                        <div className="eq-bars" aria-hidden="true">
                          {[0, 1, 2, 3, 4, 5].map((n) => (
                            <div key={n} className="eq-bar" />
                          ))}
                        </div>
                        <button
                          type="button"
                          className="mochy-play-btn"
                          onClick={() => setPlaying((p) => !p)}
                          aria-label={playing ? 'إيقاف' : 'تشغيل'}
                        >
                          {playing ? <Pause size={18} /> : <Play size={18} />}
                        </button>
                      </div>
                    </div>

                    <div style={{ fontSize: '0.72rem', fontWeight: 800, marginBottom: 4, color: 'var(--muted)' }}>
                      المعادل البارامتري (RBJ Biquad EQ):
                    </div>
                    <div className="dsp-chips">
                      {DSP_PRESETS.map((preset, idx) => (
                        <button
                          key={preset.id}
                          type="button"
                          className={`dsp-chip ${dspIdx === idx ? 'active' : ''}`}
                          onClick={() => setDspIdx(idx)}
                        >
                          {preset.label}
                        </button>
                      ))}
                    </div>
                    <div className="tafsir-box" style={{ marginTop: 9 }}>
                      <strong>الحالة الصوتية:</strong>
                      <span>{DSP_PRESETS[dspIdx].note}</span>
                    </div>
                  </motion.div>
                )}

                {tab === 'quran' && (
                  <motion.div
                    key="quran"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -6 }}
                    transition={{ duration: 0.22 }}
                  >
                    <div className="mushaf-toolbar">
                      <span style={{ fontSize: '0.78rem', fontWeight: 800 }}>المصحف الشريف · ص ١</span>
                      <div className="paper-modes" title="نمط الورق">
                        {[
                          { id: 'madinah', bg: '#F7F1E1', label: 'ورق المدينة' },
                          { id: 'emerald', bg: '#D8ECE3', label: 'أبيض زمردي' },
                          { id: 'night', bg: '#0F1418', label: 'ليلي AMOLED' },
                        ].map((p) => (
                          <button
                            key={p.id}
                            type="button"
                            className={`paper-dot ${paper === p.id ? 'active' : ''}`}
                            style={{ background: p.bg }}
                            onClick={() => setPaper(p.id)}
                            aria-label={p.label}
                          />
                        ))}
                      </div>
                    </div>

                    <div className={`mushaf-page ${paper}`}>
                      <div className="surah-banner">سورة الفاتحة — مكية · ٧ آيات</div>
                      <div className="mushaf-verses">
                        {MUSHAF_VERSES.map((v, idx) => (
                          <span
                            key={idx}
                            className={`verse-span ${verseIdx === idx ? 'selected' : ''}`}
                            onClick={() => setVerseIdx(idx)}
                          >
                            {v.text}{' '}
                          </span>
                        ))}
                      </div>
                    </div>

                    <div className="tafsir-box">
                      <strong>التفسير الميسّر (اضغط أي آية):</strong>
                      <span>{MUSHAF_VERSES[verseIdx].tafsir}</span>
                    </div>
                  </motion.div>
                )}

                {tab === 'duas' && (
                  <motion.div
                    key="duas"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -6 }}
                    transition={{ duration: 0.22 }}
                  >
                    <input
                      type="text"
                      className="p-search"
                      value={duaQuery}
                      onChange={(e) => setDuaQuery(e.target.value)}
                      placeholder="ابحث في 228 دعاءً وزيارة (بدون تشكيل)..."
                      aria-label="البحث في الأدعية"
                    />
                    <div className="dua-list">
                      {filteredDuas.length > 0 ? (
                        filteredDuas.map((d) => (
                          <div key={d.title} className="dua-item">
                            <div className="dua-item-top">
                              <span>{d.title}</span>
                              <span className="dua-badge">{d.tag}</span>
                            </div>
                            <div className="dua-excerpt">{d.excerpt}</div>
                          </div>
                        ))
                      ) : (
                        <div style={{ textAlign: 'center', color: 'var(--muted)', fontSize: '0.78rem', padding: '20px 0' }}>
                          لا توجد نتائج مطابقة
                        </div>
                      )}
                    </div>
                  </motion.div>
                )}
              </AnimatePresence>
            </div>

            {/* True 5-Slot Bottom Dock (Matches RaqeemApp.kt) */}
            <div className="phone-dock" role="tablist">
              <button type="button" className={`dock-btn ${tab === 'home' ? 'active' : ''}`} onClick={() => setTab('home')}>
                <Home size={15} />
                <span>الرئيسية</span>
              </button>
              <button type="button" className={`dock-btn ${tab === 'sections' ? 'active' : ''}`} onClick={() => setTab('sections')}>
                <LayoutGrid size={15} />
                <span>الأقسام</span>
              </button>
              <button type="button" className={`dock-btn dock-center ${tab === 'audio' ? 'active' : ''}`} onClick={() => setTab('audio')}>
                <Music size={15} />
                <span>الصوتيات</span>
              </button>
              <button type="button" className={`dock-btn ${tab === 'quran' ? 'active' : ''}`} onClick={() => setTab('quran')}>
                <BookOpen size={15} />
                <span>المصحف</span>
              </button>
              <button type="button" className={`dock-btn ${tab === 'duas' ? 'active' : ''}`} onClick={() => setTab('duas')}>
                <Sparkles size={15} />
                <span>الأدعية</span>
              </button>
            </div>
          </div>
        </div>
      </motion.div>
      <p className="phone-hint">{hintText}</p>
    </div>
  );
}
