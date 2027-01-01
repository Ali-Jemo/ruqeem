import { motion } from 'framer-motion';
import { Check } from 'lucide-react';
import { COMPARISON_ROWS } from '../data/content';

function onGlowMove(e) {
  const rect = e.currentTarget.getBoundingClientRect();
  e.currentTarget.style.setProperty('--mx', `${e.clientX - rect.left}px`);
  e.currentTarget.style.setProperty('--my', `${e.clientY - rect.top}px`);
}

export default function ComparisonSection({ t }) {
  return (
    <section className="block" id="compare">
      <div className="container">
        <motion.div
          className="section-head"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.25 }}
          transition={{ duration: 0.55 }}
        >
          <div className="section-head-copy">
            <span className="eyebrow">{t.cmpEyebrow}</span>
            <h2 className="section-title">{t.cmpTitle}</h2>
          </div>
        </motion.div>

        <motion.div
          className="compete-banner glow-card"
          onPointerMove={onGlowMove}
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.2 }}
          transition={{ duration: 0.6 }}
        >
          <div className="verse-callout">﴿ وَفِي ذَٰلِكَ فَلْيَتَنَافَسِ الْمُتَنَافِسُونَ ﴾</div>
          <span className="verse-ref">سورة المطففين — الآية ٢٦</span>
          <p className="compete-lead">{t.cmpLead}</p>

          <div className="size-bars" aria-label="مقارنة حجم التطبيق">
            <div className="sb-row">
              <span style={{ color: 'var(--accent)' }}>رقيم (v1.6.0)</span>
              <div className="sb-track">
                <motion.div
                  className="sb-fill raqeem"
                  initial={{ width: '0%' }}
                  whileInView={{ width: '14%' }}
                  viewport={{ once: true, amount: 0.5 }}
                  transition={{ duration: 1.0, ease: [0.16, 1, 0.3, 1] }}
                />
              </div>
              <span style={{ color: 'var(--accent)', textAlign: 'end', fontVariantNumeric: 'tabular-nums' }}>
                7.34 MB
              </span>
            </div>

            <div className="sb-row">
              <span style={{ color: 'var(--muted)' }}>حقيبة المؤمن</span>
              <div className="sb-track">
                <motion.div
                  className="sb-fill other"
                  initial={{ width: '0%' }}
                  whileInView={{ width: '100%' }}
                  viewport={{ once: true, amount: 0.5 }}
                  transition={{ duration: 1.15, delay: 0.1, ease: [0.16, 1, 0.3, 1] }}
                />
              </div>
              <span style={{ color: 'var(--muted)', textAlign: 'end', fontVariantNumeric: 'tabular-nums' }}>
                ~54.1 MB
              </span>
            </div>
          </div>
        </motion.div>

        <motion.div
          className="cmp-shell"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.15 }}
          transition={{ duration: 0.6 }}
        >
          <table className="cmp-table">
            <thead>
              <tr>
                <th>معيار المقارنة</th>
                <th className="col-raqeem">رقيم — Ruqeem v1.6.0</th>
                <th>حقيبة المؤمن (الإصدار التقليدي)</th>
              </tr>
            </thead>
            <tbody>
              {COMPARISON_ROWS.map((row) => (
                <tr key={row.feature}>
                  <td className="col-feat">{row.feature}</td>
                  <td className="col-raqeem">
                    <span className="chk">
                      <Check size={12} strokeWidth={3} />
                    </span>
                    {row.raqeem}
                  </td>
                  <td className="col-other">{row.other}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="cmp-foot">
            <span>
              الهدف ليس الانتقاص من أي مشروع خيري، بل دفع جودة التطبيقات الإسلامية إلى مستوى عالمي ينتفع به الجميع.
            </span>
            <a href="#download" style={{ color: 'var(--accent)', fontWeight: 800, textDecoration: 'none' }}>
              جرّب رقيم واحكم بنفسك ←
            </a>
          </div>
        </motion.div>
      </div>
    </section>
  );
}
