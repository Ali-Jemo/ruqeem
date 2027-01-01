import { useState } from 'react';
import { motion } from 'framer-motion';
import { BookMarked, BookOpen, Clock, Music2, Zap } from 'lucide-react';
import { SECTIONS_CATALOG } from '../data/content';

function onGlowMove(e) {
  const rect = e.currentTarget.getBoundingClientRect();
  e.currentTarget.style.setProperty('--mx', `${e.clientX - rect.left}px`);
  e.currentTarget.style.setProperty('--my', `${e.clientY - rect.top}px`);
}

const CARDS = [
  {
    span: 'span-7',
    icon: BookOpen,
    title: 'المصحف الشريف 604 صفحة والتفسير الميسّر',
    desc: 'تصفّح سلس برسم عثماني مع وضع الصفحتين للتابلت، 3 أنماط ورقية مريحة، بحث فوري بدون تشكيل، وتحميل التلاوات لـ 5 قرّاء للاستماع دون إنترنت.',
    stats: [['114', 'سورة'], ['6,236', 'آية'], ['604', 'صفحة'], ['570', 'تلاوة قابلة للحفظ']],
  },
  {
    span: 'span-5',
    icon: BookMarked,
    title: 'المكتبة الإسلامية الشاملة',
    desc: 'نصوص كاملة مشكولة وغير مختصرة مع تمرير تلقائي وبحث ذكي — مضغوطة في حزمة 516 KB فقط دون إنترنت.',
    stats: [['228', 'دعاءً وزيارة'], ['54', 'الصحيفة السجادية'], ['470', 'حكمة']],
  },
  {
    span: 'span-4',
    icon: Zap,
    title: 'محرك Liquid Glass v3',
    desc: 'بلور زجاجي يتكيّف تلقائياً مع قدرات الجهاز (Ultra 120Hz، متوازن 30Hz، وخفيف جداً 0% GPU) بزمن رسم 0.01ms.',
    stats: [['120Hz', 'تمرير'], ['600×', 'توفير ذاكرة']],
  },
  {
    span: 'span-4',
    icon: Music2,
    title: 'استوديو رقيم الصوتي (Mochy)',
    desc: 'معالج DSP بارامتري (RBJ Biquad)، 11 إعداد EQ، كلمات متزامنة، وضع Split-View للتابلت، وبحث صوتي شامل.',
    stats: [['11', 'إعداد EQ'], ['2048-pt', 'FFT']],
  },
  {
    span: 'span-4',
    icon: Clock,
    title: 'مواقيت دقيقة وبوصلة AR',
    desc: 'قاعدة +7,239 مدينة (155 مدينة عراقية) دون إنترنت، أذان دقيق لـ 3 أيام، قوس شمسي/قمري، وتقويم هجري وميلادي.',
    stats: [['7,239', 'مدينة'], ['6', 'مؤذنين']],
  },
];

export default function FeaturesBento({ t }) {
  const [cat, setCat] = useState('worship');

  return (
    <section className="block" id="features">
      <div className="container">
        <motion.div
          className="section-head"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.25 }}
          transition={{ duration: 0.55 }}
        >
          <div className="section-head-copy">
            <span className="eyebrow">{t.featEyebrow}</span>
            <h2 className="section-title">{t.featTitle}</h2>
            <p className="section-desc">{t.featDesc}</p>
          </div>
        </motion.div>

        <div className="bento-grid">
          {CARDS.map((card, i) => {
            const Icon = card.icon;
            return (
              <motion.article
                key={card.title}
                className={`bento-card glow-card ${card.span}`}
                onPointerMove={onGlowMove}
                initial={{ opacity: 0, y: 20 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true, amount: 0.2 }}
                transition={{ duration: 0.55, delay: i * 0.06, ease: [0.16, 1, 0.3, 1] }}
              >
                <div>
                  <div className="card-icon">
                    <Icon size={21} />
                  </div>
                  <h3>{card.title}</h3>
                  <p>{card.desc}</p>
                </div>
                <div className="stat-row">
                  {card.stats.map(([num, lbl]) => (
                    <div key={lbl} className="stat-pill">
                      <span>{num}</span> {lbl}
                    </div>
                  ))}
                </div>
              </motion.article>
            );
          })}
        </div>

        <motion.div
          className="index-bar"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.2 }}
          transition={{ duration: 0.55 }}
        >
          <div className="index-top">
            <div>
              <strong style={{ fontSize: '1rem' }}>دليل الأقسام الكامل داخل التطبيق (25 قسماً)</strong>
              <div style={{ fontSize: '0.82rem', color: 'var(--muted)' }}>
                مرتّبة وفق البنية الفعلية لشاشة الأقسام دون ازدحام
              </div>
            </div>
            <div className="filter-pills" role="tablist">
              {[
                { id: 'worship', label: 'القرآن والعبادات (12)' },
                { id: 'tools', label: 'المواقيت والأدوات (8)' },
                { id: 'seasons', label: 'المواسم والتخصيص (5)' },
              ].map((tab) => (
                <button
                  key={tab.id}
                  type="button"
                  className={`f-pill ${cat === tab.id ? 'active' : ''}`}
                  onClick={() => setCat(tab.id)}
                >
                  {tab.label}
                </button>
              ))}
            </div>
          </div>

          <div className="sec-chips">
            {(SECTIONS_CATALOG[cat] || []).map(([title, badge], idx) => (
              <motion.span
                key={`${cat}-${title}`}
                className="sec-chip"
                initial={{ opacity: 0, y: 6, scale: 0.96 }}
                animate={{ opacity: 1, y: 0, scale: 1 }}
                transition={{ duration: 0.24, delay: idx * 0.025 }}
              >
                {title} <small>{badge}</small>
              </motion.span>
            ))}
          </div>
        </motion.div>
      </div>
    </section>
  );
}
