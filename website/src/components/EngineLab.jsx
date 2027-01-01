import { useState } from 'react';
import { motion } from 'framer-motion';
import { Check, Cpu, Gauge, Palette } from 'lucide-react';

const PROFILES = [
  {
    id: 'ultra',
    labelAr: 'Ultra · 120Hz',
    labelEn: 'Ultra · 120Hz',
    fps: '120 fps',
    gpuPct: 24,
    mem: '0.01 ms',
    noteAr: 'للأجهزة الرائدة: بلور عتادي فوري، 120 إطار/ثانية، وزجاج سائل كامل.',
    noteEn: 'Flagship phones: hardware RenderEffect blur at full 120Hz fluidity.',
  },
  {
    id: 'balanced',
    labelAr: 'متوازن · 30Hz',
    labelEn: 'Balanced · 30Hz',
    fps: '60 fps UI',
    gpuPct: 12,
    mem: '5× أقل GPU',
    noteAr: 'توفير 5 أضعاف من عبء الـ GPU مع الحفاظ على جمال الأغلفة الضبابية المخبوزة.',
    noteEn: '5× lower GPU load while preserving smooth pre-blurred glass aesthetics.',
  },
  {
    id: 'lite',
    labelAr: 'خفيف جداً · 0% GPU',
    labelEn: 'Ultra-Lite · 0% GPU',
    fps: '60 fps',
    gpuPct: 2,
    mem: '0% FBO',
    noteAr: 'للهواتف الاقتصادية وأندرويد 7–11 ووضع توفير البطارية: سلاسة تامة بدون أي استنزاف.',
    noteEn: 'Budget devices & Android 7–11: zero offscreen FBO passes, maximum battery.',
  },
];

export default function EngineLab({ lang, accents, accentId, setAccentId }) {
  const [profileId, setProfileId] = useState('ultra');
  const active = PROFILES.find((p) => p.id === profileId) || PROFILES[0];

  return (
    <section className="ob-section" id="engine">
      <div className="ob-container">
        <motion.div
          className="ob-sec-head"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.6 }}
        >
          <span className="ob-kicker">Liquid Glass Engine v3</span>
          <h2>
            {lang === 'ar'
              ? 'أداء يتكيّف مع جهازك، وهوية تتكيّف مع ذوقك'
              : 'Adaptive performance & live color identity'}
          </h2>
        </motion.div>

        <div className="ob-lab-grid">
          {/* Performance Telemetry Panel */}
          <div className="ob-bento-card">
            <div>
              <span className="ob-tag"><Cpu size={12} /> RaqeemPerformanceProfile</span>
              <h3 style={{ fontSize: '1.22rem', marginBottom: '0.85rem' }}>
                {lang === 'ar' ? 'تصنيف ذكي لقدرات الجهاز والبطارية' : 'Automatic Device & Battery Profiling'}
              </h3>
              <div className="ob-eq-pills">
                {PROFILES.map((p) => (
                  <button
                    key={p.id}
                    type="button"
                    className={p.id === profileId ? 'is-active' : ''}
                    onClick={() => setProfileId(p.id)}
                  >
                    {lang === 'ar' ? p.labelAr : p.labelEn}
                  </button>
                ))}
              </div>
              <p style={{ color: 'var(--muted)', fontSize: '0.9rem' }}>
                {lang === 'ar' ? active.noteAr : active.noteEn}
              </p>
            </div>

            <div className="ob-telemetry">
              <div className="ob-tel-row">
                <span><Gauge size={13} /> {lang === 'ar' ? 'استهلاك طبقة الـ GPU' : 'GPU Backdrop Load'}</span>
                <strong className="ob-mono">{active.gpuPct}%</strong>
              </div>
              <div className="ob-tel-bar">
                <motion.div
                  className="ob-tel-fill"
                  animate={{ width: `${Math.max(4, active.gpuPct * 3.2)}%` }}
                  transition={{ type: 'spring', stiffness: 260, damping: 28 }}
                />
              </div>
              <div className="ob-tel-metrics">
                <div><small>{lang === 'ar' ? 'السلاسة' : 'Fluidity'}</small><strong className="ob-mono">{active.fps}</strong></div>
                <div><small>{lang === 'ar' ? 'بلور الغلاف' : 'Cover Blur'}</small><strong className="ob-mono">{active.mem}</strong></div>
                <div><small>{lang === 'ar' ? 'الذاكرة' : 'Memory'}</small><strong className="ob-mono">-600×</strong></div>
              </div>
            </div>
          </div>

          {/* Live Accent & Identity Switcher */}
          <div className="ob-bento-card">
            <div>
              <span className="ob-tag"><Palette size={12} /> {lang === 'ar' ? 'هوية لونية حيّة' : 'Live Accent Identity'}</span>
              <h3 style={{ fontSize: '1.22rem', marginBottom: '0.45rem' }}>
                {lang === 'ar' ? 'اختر لون الإضاءة وشاهد الموقع يتغيّر فوراً' : 'Pick a Raqeem palette to transform the site'}
              </h3>
              <p style={{ color: 'var(--muted)', fontSize: '0.9rem' }}>
                {lang === 'ar'
                  ? 'مستوحاة من ألوان التطبيق الـ 12 مع تناغم فوري في خلفية الـ WebGL والمؤشرات.'
                  : 'Derived from Raqeem’s 12 handcrafted palettes, synced live with the WebGL starfield.'}
              </p>
            </div>

            <div className="ob-palette-grid">
              {accents.map((acc) => {
                const isOn = acc.id === accentId;
                return (
                  <motion.button
                    key={acc.id}
                    whileHover={{ y: -2 }}
                    whileTap={{ scale: 0.96 }}
                    type="button"
                    className={`ob-pal-btn ${isOn ? 'is-on' : ''}`}
                    onClick={() => setAccentId(acc.id)}
                  >
                    <span className="ob-pal-dot" style={{ background: acc.color }}>
                      {isOn && <Check size={12} />}
                    </span>
                    <span>{lang === 'ar' ? acc.nameAr : acc.nameEn}</span>
                  </motion.button>
                );
              })}
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
