import { useEffect, useRef } from 'react';
import * as THREE from 'three';

export default function CelestialCanvas({ mode = 'dark' }) {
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

    // 1. Celestial Starfield Particles
    const count = 900;
    const positions = new Float32Array(count * 3);
    const colors = new Float32Array(count * 3);
    const isLight = mode === 'light';

    const cPrimary = new THREE.Color(isLight ? '#0F766E' : '#34D399');
    const cGold = new THREE.Color(isLight ? '#B45309' : '#E5C07B');
    const cWhite = new THREE.Color(isLight ? '#52525B' : '#E4E4E7');

    for (let i = 0; i < count; i++) {
      const r = 3.2 + Math.random() * 11;
      const theta = Math.random() * Math.PI * 2;
      const phi = Math.acos(2 * Math.random() - 1);
      positions[i * 3] = r * Math.sin(phi) * Math.cos(theta);
      positions[i * 3 + 1] = r * Math.sin(phi) * Math.sin(theta) * 0.65;
      positions[i * 3 + 2] = (Math.random() - 0.5) * 9 - 2;

      const pick = Math.random();
      const col = pick < 0.22 ? cPrimary : pick < 0.36 ? cGold : cWhite;
      colors[i * 3] = col.r;
      colors[i * 3 + 1] = col.g;
      colors[i * 3 + 2] = col.b;
    }

    const starGeo = new THREE.BufferGeometry();
    starGeo.setAttribute('position', new THREE.BufferAttribute(positions, 3));
    starGeo.setAttribute('color', new THREE.BufferAttribute(colors, 3));

    const starMat = new THREE.PointsMaterial({
      size: isLight ? 0.045 : 0.052,
      vertexColors: true,
      transparent: true,
      opacity: isLight ? 0.32 : 0.62,
      depthWrite: false,
      blending: isLight ? THREE.NormalBlending : THREE.AdditiveBlending,
    });
    const stars = new THREE.Points(starGeo, starMat);
    scene.add(stars);

    // 2. Delicate Sacred Astrolabe Orbital Rings
    const ringGroup = new THREE.Group();
    const ringMat1 = new THREE.MeshBasicMaterial({
      color: isLight ? 0x0f766e : 0x34d399,
      transparent: true,
      opacity: isLight ? 0.1 : 0.14,
      wireframe: false,
    });
    const ringMat2 = new THREE.MeshBasicMaterial({
      color: isLight ? 0xb45309 : 0xe5c07b,
      transparent: true,
      opacity: isLight ? 0.09 : 0.12,
    });

    const ring1Geo = new THREE.TorusGeometry(4.2, 0.008, 12, 140);
    const ring2Geo = new THREE.TorusGeometry(5.6, 0.006, 12, 160);
    const ring1 = new THREE.Mesh(ring1Geo, ringMat1);
    const ring2 = new THREE.Mesh(ring2Geo, ringMat2);
    ring1.rotation.set(1.12, 0.25, 0);
    ring2.rotation.set(0.88, -0.45, 0.3);
    ringGroup.position.set(0, 0.4, -3.5);
    ringGroup.add(ring1, ring2);
    scene.add(ringGroup);

    const pointer = { x: 0, y: 0, tx: 0, ty: 0 };
    const onPointerMove = (e) => {
      pointer.tx = (e.clientX / window.innerWidth - 0.5) * 2;
      pointer.ty = (e.clientY / window.innerHeight - 0.5) * 2;
    };
    window.addEventListener('pointermove', onPointerMove, { passive: true });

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
      pointer.x += (pointer.tx - pointer.x) * 0.04;
      pointer.y += (pointer.ty - pointer.y) * 0.04;

      stars.rotation.y = elapsed * 0.028 + pointer.x * 0.16;
      stars.rotation.x = Math.sin(elapsed * 0.08) * 0.05 + pointer.y * 0.1;

      ring1.rotation.z = elapsed * 0.06;
      ring2.rotation.z = -elapsed * 0.04;
      ringGroup.rotation.y = pointer.x * 0.22;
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
      window.removeEventListener('resize', onResize);
      starGeo.dispose();
      starMat.dispose();
      ring1Geo.dispose();
      ring2Geo.dispose();
      ringMat1.dispose();
      ringMat2.dispose();
      renderer.dispose();
      if (renderer.domElement.parentNode === host) {
        host.removeChild(renderer.domElement);
      }
    };
  }, [mode]);

  return <div ref={hostRef} className="celestial-canvas" aria-hidden="true" />;
}
