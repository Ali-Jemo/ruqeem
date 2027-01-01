// Exact 12 handcrafted color palettes from app/src/main/java/com/example/ui/theme/Color.kt

export const THEMES = [
  { id: 'emerald',  nameAr: 'زمردي رقيم',    nameEn: 'Emerald',  light: '#126E53', dark: '#56CAA2', onDark: '#032D1F', lightBg: '#F2F5F3', darkBg: '#0B0E11', darkSurf: '#151B20', darkSurf2: '#1E262E', gold: '#DCC07C', goldLight: '#9A7228' },
  { id: 'lapis',    nameAr: 'لازورد سومر',   nameEn: 'Lapis',    light: '#255B8F', dark: '#79B2EF', onDark: '#07284A', lightBg: '#F1F4F8', darkBg: '#0B0F15', darkSurf: '#161E29', darkSurf2: '#212C3A', gold: '#DCC07C', goldLight: '#9A7228' },
  { id: 'ruby',     nameAr: 'ياقوت كربلاء',  nameEn: 'Ruby',     light: '#8F283D', dark: '#E48496', onDark: '#3A0A14', lightBg: '#F8F4F5', darkBg: '#100B0D', darkSurf: '#1F1519', darkSurf2: '#2B1E23', gold: '#E0C57C', goldLight: '#9A7228' },
  { id: 'najaf',    nameAr: 'ذهب النجف',     nameEn: 'Najaf',    light: '#916920', dark: '#DFBE72', onDark: '#382807', lightBg: '#F7F4EE', darkBg: '#0F0D09', darkSurf: '#1D1913', darkSurf2: '#29231A', gold: '#DFBE72', goldLight: '#8B6218' },
  { id: 'sage',     nameAr: 'زيتون المدينة', nameEn: 'Sage',     light: '#46694C', dark: '#93CA9B', onDark: '#102A15', lightBg: '#F3F6F3', darkBg: '#0B0F0C', darkSurf: '#171F19', darkSurf2: '#222D25', gold: '#DCC07C', goldLight: '#8E6A26' },
  { id: 'andalus',  nameAr: 'فيروز الأندلس', nameEn: 'Andalus',  light: '#1B6C7A', dark: '#70C4D3', onDark: '#062B32', lightBg: '#F2F7F8', darkBg: '#0A0F11', darkSurf: '#151F24', darkSurf2: '#1F2D34', gold: '#E3A67F', goldLight: '#9E5E36' },
  { id: 'indigo',   nameAr: 'نيلي بغداد',    nameEn: 'Indigo',   light: '#3E4A91', dark: '#A3AEEB', onDark: '#121840', lightBg: '#F3F4F9', darkBg: '#0A0C13', darkSurf: '#151A29', darkSurf2: '#21273B', gold: '#DCC07C', goldLight: '#9A7228' },
  { id: 'rose',     nameAr: 'ورد دمشقي',     nameEn: 'Rose',     light: '#8F3F65', dark: '#E197B7', onDark: '#3B1125', lightBg: '#F8F4F6', darkBg: '#100B0E', darkSurf: '#1F161C', darkSurf2: '#2C1F28', gold: '#DFBE72', goldLight: '#946B26' },
  { id: 'desert',   nameAr: 'رمال البادية',  nameEn: 'Desert',   light: '#9B522D', dark: '#E5A47E', onDark: '#3D1C0B', lightBg: '#F8F4F0', darkBg: '#110D0A', darkSurf: '#201A14', darkSurf2: '#2D241D', gold: '#E5A47E', goldLight: '#8F4C24' },
  { id: 'kiswah',   nameAr: 'كسوة الكعبة',   nameEn: 'Kiswah',   light: '#24272C', dark: '#E0C57C', onDark: '#1C1606', lightBg: '#F4F4F2', darkBg: '#08080A', darkSurf: '#14161A', darkSurf2: '#1F2229', gold: '#E0C57C', goldLight: '#9A7228' },
  { id: 'slate',    nameAr: 'رمادي سويسري',  nameEn: 'Slate',    light: '#42505F', dark: '#AABCCF', onDark: '#131D27', lightBg: '#F3F5F7', darkBg: '#0B0D10', darkSurf: '#171B21', darkSurf2: '#222830', gold: '#C5D1DD', goldLight: '#5C6E80' },
  { id: 'amethyst', nameAr: 'جمشت ليلي',     nameEn: 'Amethyst', light: '#663B96', dark: '#C1A4E5', onDark: '#230E3B', lightBg: '#F6F4F9', darkBg: '#0D0A12', darkSurf: '#1B1625', darkSurf2: '#282136', gold: '#DCC07C', goldLight: '#9A7228' },
];

export const THEME_PRESETS = [
  { id: 'emerald-light', labelAr: 'نهار الزمرد', labelEn: 'Emerald Day',  theme: 'emerald', mode: 'light' },
  { id: 'najaf-light',   labelAr: 'وقار النجف',  labelEn: 'Najaf Gold',   theme: 'najaf',   mode: 'light' },
  { id: 'sage-light',    labelAr: 'هدوء الزيتون', labelEn: 'Madinah Sage', theme: 'sage',    mode: 'light' },
  { id: 'lapis-dark',    labelAr: 'ليل هادئ',    labelEn: 'Calm Night',   theme: 'lapis',   mode: 'dark' },
  { id: 'kiswah-amoled', labelAr: 'سواد AMOLED', labelEn: 'Pure AMOLED',  theme: 'kiswah',  mode: 'amoled' },
];
