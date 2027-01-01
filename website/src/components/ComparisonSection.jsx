import { motion } from 'framer-motion';
import { Check, Minus } from 'lucide-react';
import { COMPARISON_ROWS } from '../data/content';

export default function ComparisonSection({ t, lang }) {
  return (
    <section className="section" id="compare">
      <div className="container">
        <motion.div
          className="section-head-center"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.3 }}
          transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
        >
          <span className="eyebrow">{t.compareEyebrow}</span>
          <h2>{t.compareTitle}</h2>
          <p className="section-lead">{t.compareLead}</p>
        </motion.div>

        <motion.div
          className="cmp-table-wrap"
          initial={{ opacity: 0, y: 24 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.15 }}
          transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
        >
          <div className="cmp-row cmp-head">
            <div>{t.colFeature}</div>
            <div className="cmp-raqeem-col">{t.colRaqeem}</div>
            <div>{t.colOther}</div>
          </div>

          {COMPARISON_ROWS.map((row, idx) => (
            <motion.div
              key={row.featureEn}
              className="cmp-row cmp-data-row"
              initial={{ opacity: 0, y: 12 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.4, delay: idx * 0.04, ease: [0.16, 1, 0.3, 1] }}
            >
              <div className="cmp-feature">
                {lang === 'ar' ? row.featureAr : row.featureEn}
              </div>
              <div className="cmp-raqeem">
                <Check size={15} className="cmp-check" />
                <span>{lang === 'ar' ? row.raqeemAr : row.raqeemEn}</span>
              </div>
              <div className="cmp-other">
                <Minus size={14} className="cmp-minus" />
                <span>{lang === 'ar' ? row.otherAr : row.otherEn}</span>
              </div>
            </motion.div>
          ))}
        </motion.div>
      </div>
    </section>
  );
}
