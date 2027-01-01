import { motion } from 'framer-motion';
import { APP_ASSETS } from '../data/assets';

const ARTWORKS = [
  {
    img: APP_ASSETS.sanctuary,
    badge: 'الشاشة الرئيسية',
    title: 'واجهة الحرم الزمردية',
    desc: 'خلفية حيّة تتناغم مع أوقات الفجر والنهار والمغرب والليل.',
  },
  {
    img: APP_ASSETS.quran,
    badge: 'المصحف 604 صفحة',
    title: 'القرآن والتفسير الميسّر',
    desc: 'قراءة مريحة للعين وبحث فوري بدون تشكيل.',
  },
  {
    img: APP_ASSETS.arbaeen,
    badge: 'دليل الزائر والأربعين',
    title: 'العتبات والمزارات',
    desc: '18 مزاراً، 49 زيارة كاملة، وعدّاد خطوات المسير.',
  },
];

export default function ArtworkGallery() {
  return (
    <section className="block" id="visuals">
      <div className="container">
        <motion.div
          className="section-head"
          initial={{ opacity: 0, y: 18 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true, amount: 0.25 }}
          transition={{ duration: 0.55 }}
        >
          <div className="section-head-copy">
            <span className="eyebrow">الأعمال الفنية الفعلية من موارد التطبيق</span>
            <h2 className="section-title">هوية بصرية مستلهمة من السكينة والعمارة الإسلامية</h2>
          </div>
        </motion.div>

        <div className="gallery-strip">
          {ARTWORKS.map((art, i) => (
            <motion.div
              key={art.title}
              className="art-tile"
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.6, delay: i * 0.09, ease: [0.16, 1, 0.3, 1] }}
            >
              <img src={art.img} alt={art.title} />
              <div className="art-in">
                <span className="art-badge">{art.badge}</span>
                <h3>{art.title}</h3>
                <p>{art.desc}</p>
              </div>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  );
}
