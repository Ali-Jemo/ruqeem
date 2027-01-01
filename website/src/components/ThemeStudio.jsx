import { motion } from 'framer-motion';
import { THEME_PRESETS, THEMES } from '../data/themes';

export default function ThemeStudio({
  t,
  lang,
  themeId,
  setThemeId,
  resolvedMode,
  setModeSelection,
  surface,
  setSurface,
  activeTheme,
}) {
  const activeHex = resolvedMode === 'light' ? activeTheme.light : activeTheme.dark;

  return (
    <section className="block" id="themes">
      <div className="container">
        <motion.div
          className="section-head"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.25 }}
          transition={{ duration: 0.55 }}
        >
          <div className="section-head-copy">
            <span className="eyebrow">{t.themeEyebrow}</span>
            <h2 className="section-title">{t.themeTitle}</h2>
            <p className="section-desc">{t.themeDesc}</p>
          </div>
          <div className="mode-switch" role="group" aria-label="نمط الأسطح">
            {[
              { id: 'glass', label: 'زجاجي' },
              { id: 'neumorph', label: 'ناعم مجسّم' },
              { id: 'flat', label: 'مسطّح' },
            ].map((s) => (
              <button
                key={s.id}
                type="button"
                className={`mode-btn ${surface === s.id ? 'active' : ''}`}
                onClick={() => setSurface(s.id)}
              >
                {s.label}
              </button>
            ))}
          </div>
        </motion.div>

        <motion.div
          className="studio-card"
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.2 }}
          transition={{ duration: 0.6 }}
        >
          <div className="studio-top">
            <div className="preset-row" aria-label="تشكيلات سريعة">
              {THEME_PRESETS.map((p) => {
                const isActive = themeId === p.theme && resolvedMode === p.mode;
                return (
                  <button
                    key={p.id}
                    type="button"
                    className={`preset-btn ${isActive ? 'active' : ''}`}
                    onClick={() => {
                      setThemeId(p.theme);
                      setModeSelection(p.mode);
                    }}
                  >
                    {lang === 'ar' ? p.labelAr : p.labelEn}
                  </button>
                );
              })}
            </div>
            <span
              style={{
                fontSize: '0.8rem',
                fontWeight: 700,
                color: 'var(--accent)',
                fontVariantNumeric: 'tabular-nums',
              }}
            >
              {lang === 'ar' ? activeTheme.nameAr : activeTheme.nameEn} · {activeHex}
            </span>
          </div>

          <div className="swatch-grid" role="radiogroup" aria-label="ثيمات رقيم الـ 12">
            {THEMES.map((item) => (
              <button
                key={item.id}
                type="button"
                className={`swatch ${themeId === item.id ? 'active' : ''}`}
                onClick={() => setThemeId(item.id)}
              >
                <span
                  className="swatch-circle"
                  style={{ background: `linear-gradient(135deg, ${item.light}, ${item.dark})` }}
                />
                <span className="swatch-name">{lang === 'ar' ? item.nameAr : item.nameEn}</span>
              </button>
            ))}
          </div>
        </motion.div>
      </div>
    </section>
  );
}
