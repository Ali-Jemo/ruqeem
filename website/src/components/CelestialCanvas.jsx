import { useEffect, useRef } from 'react';
import * as THREE from 'three';

export default function CelestialCanvas({ mode = 'dark', accentColor = '#34D399' }) {
  const hostRef = useRef(null);

  useEffect(() => {
    const host = hostRef.current;
    if (!host) return;

    const prefersReduced =
      typeof window !== 'undefined' &&
      window.matchMedia &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    let renderer;
    try {
      renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true, powerPreference: 'high-performance' });
    } catch {
      return;
    }

    const width = host.clientWidth || window.innerWidth;
    const height = host.clientHeight || window.innerHeight;
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.setSize(width, height);
    host.appendChild(renderer.domElement);

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(48, width / height, 0.1, 100);
    camera.position.z = 11;

    const isLight = mode === 'light';
    const count = 1100;
    const positions = new Float32Array(count * 3);
    const colors = new Float32Array(count * 3);

    const cPrimary = new THREE.Color(accentColor);
    const cGold = new THREE.Color(isLight ? '#B45309' : '#E5C07B');
    const cWhite = new THREE.Color(isLight ? '#52525B' : '#E4E4E7');

    for (let i = 0; i < count; i++) {
      const r = 3.0 + Math.random() * 12;
      const theta = Math.random() * Math.PI * 2;
      const phi = Math.acos(2 * Math.random() - 1);
      positions[i * 3] = r * Math.sin(phi) * Math.cos(theta);
      positions[i * 3 + 1] = r * Math.sin(phi) * Math.sin(theta) * 0.68;
      positions[i * 3 + 2] = (Math.random() - 0.5) * 10 - 2;

      const pick = Math.random();
      const col = pick < 0.25 ? cPrimary : pick < 0.4 ? cGold : cWhite;
      colors[i * 3] = col.r;
      colors[i * 3 + 1] = col.g;
      colors[i * 3 + 2] = col.b;
    }

    const starGeo = new THREE.BufferGeometry();
    starGeo.setAttribute('position', new THREE.BufferAttribute(positions, 3));
    starGeo.setAttribute('color', new THREE.BufferAttribute(colors, 3));

    const starMat = new THREE.PointsMaterial({
      size: isLight ? 0.045 : 0.055,
      vertexColors: true,
      transparent: true,
      opacity: isLight ? 0.3 : 0.68,
      depthWrite: false,
      blending: isLight ? THREE.NormalBlending : THREE.AdditiveBlending,
    });
    const stars = new THREE.Points(starGeo, starMat);
    scene.add(stars);

    // 3 Sacred Astrolabe Orbital Rings
    const ringGroup = new THREE.Group();
    const ringMat1 = new THREE.MeshBasicMaterial({ color: cPrimary, transparent: true, opacity: isLight ? 0.1 : 0.16 });
    const ringMat2 = new THREE.MeshBasicMaterial({ color: cGold, transparent: true, opacity: isLight ? 0.09 : 0.13 });
    const ringMat3 = new THREE.MeshBasicMaterial({ color: cWhite, transparent: true, opacity: isLight ? 0.06 : 0.08 });

    const ring1Geo = new THREE.TorusGeometry(4.1, 0.009, 12, 160);
    const ring2Geo = new THREE.TorusGeometry(5.5, 0.007, 12, 160);
    const ring3Geo = new THREE.TorusGeometry(6.8, 0.005, 12, 180);

    const ring1 = new THREE.Mesh(ring1Geo, ringMat1);
    const ring2 = new THREE.Mesh(ring2Geo, ringMat2);
    const ring3 = new THREE.Mesh(ring3Geo, ringMat3);
    ring1.rotation.set(1.12, 0.25, 0);
    ring2.rotation.set(0.85, -0.45, 0.3);
    ring3.rotation.set(1.42, 0.6, -0.2);

    ringGroup.position.set(0, 0.45, -3.5);
    ringGroup.add(ring1, ring2, ring3);
    scene.add(ringGroup);

    const pointer = { x: 0, y: 0, tx: 0, ty: 0, scroll: 0 };
    const onPointerMove = (e) => {
      pointer.tx = (e.clientX / window.innerWidth - 0.5) * 2;
      pointer.ty = (e.clientY / window.innerHeight - 0.5) * 2;
    };
    const onScroll = () => {
      pointer.scroll = Math.min(1, window.scrollY / 900);
    };
    window.addEventListener('pointermove', onPointerMove, { passive: true });
    window.addEventListener('scroll', onScroll, { passive: true });

    const onResize = () => {
      if (!host) return;
      const w = host.clientWidth || window.innerWidth;
      const h = host.clientHeight || window.innerHeight;
      camera.aspect = w / h;
      camera.updateProjectionMatrix();
      renderer.setSize(w, h);
    };
    window.addEventListener('resize', onResize);

    let rafId = 0;
    const clock = new THREE.Clock();

    const animate = () => {
      const elapsed = clock.getElapsedTime();
      pointer.x += (pointer.tx - pointer.x) * 0.045;
      pointer.y += (pointer.ty - pointer.y) * 0.045;

      camera.position.z = 11 + pointer.scroll * 2.4;
      camera.position.y = -pointer.scroll * 0.8;

      stars.rotation.y = elapsed * 0.025 + pointer.x * 0.18;
      stars.rotation.x = Math.sin(elapsed * 0.08) * 0.05 + pointer.y * 0.1;

      ring1.rotation.z = elapsed * 0.06;
      ring2.rotation.z = -elapsed * 0.042;
      ring3.rotation.z = elapsed * 0.025;
      ringGroup.rotation.y = pointer.x * 0.24;
      ringGroup.rotation.x = pointer.y * 0.14;

      renderer.render(scene, camera);
      if (!prefersReduced) {
        rafId = requestAnimationFrame(animate);
      }
    };
    animate();

    return () => {
      cancelAnimationFrame(rafId);
      window.removeEventListener('pointermove', onPointerMove);
      window.removeEventListener('scroll', onScroll);
      window.removeEventListener('resize', onResize);
      starGeo.dispose();
      starMat.dispose();
      ring1Geo.dispose();
      ring2Geo.dispose();
      ring3Geo.dispose();
      ringMat1.dispose();
      ringMat2.dispose();
      ringMat3.dispose();
      renderer.dispose();
      if (renderer.domElement.parentNode === host) {
        host.removeChild(renderer.domElement);
      }
    };
  }, [mode, accentColor]);

  return <div ref={hostRef} className="celestial-canvas" aria-hidden="true" />;
}
