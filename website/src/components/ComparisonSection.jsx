import { Check, Minus } from 'lucide-react';
import { COMPARISON_ROWS } from '../data/content';

export default function ComparisonSection({ t, lang }) {
  return (
    <section className="section" id="compare">
      <div className="container">
        <div className="section-head-center">
          <span className="eyebrow">{t.compareEyebrow}</span>
          <h2>{t.compareTitle}</h2>
          <p className="section-lead">{t.compareLead}</p>
        </div>

        <div className="cmp-table-wrap">
          <div className="cmp-row cmp-head">
            <div>{t.colFeature}</div>
            <div className="cmp-raqeem-col">{t.colRaqeem}</div>
            <div>{t.colOther}</div>
          </div>

          {COMPARISON_ROWS.map((row) => (
            <div key={row.featureEn} className="cmp-row">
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
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
