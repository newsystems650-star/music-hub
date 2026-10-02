import React, { useState } from 'react';

export default function App() {
  const [activeTab, setActiveTab] = useState<'catalog' | 'vault' | 'subscriptions'>('catalog');
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentSong, setCurrentSong] = useState('Neon Skyline - RetroWave Pulse');

  return (
    <div style={{ background: '#090D16', color: '#F9FAFB', minHeight: '100vh', fontFamily: 'sans-serif', padding: '24px' }}>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '1px solid #1F2937', paddingBottom: '16px' }}>
        <div>
          <h1 style={{ margin: 0, fontSize: '24px', color: '#8B5CF6' }}>MusicHub SaaS Cloud</h1>
          <p style={{ margin: '4px 0 0', fontSize: '13px', color: '#9CA3AF' }}>Enterprise Audio Streaming & Copyright DRM Protected Platform</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <button onClick={() => setActiveTab('catalog')} style={{ background: activeTab === 'catalog' ? '#8B5CF6' : '#1F2937', color: '#fff', border: 'none', padding: '8px 16px', borderRadius: '8px', cursor: 'pointer' }}>Catalog</button>
          <button onClick={() => setActiveTab('vault')} style={{ background: activeTab === 'vault' ? '#8B5CF6' : '#1F2937', color: '#fff', border: 'none', padding: '8px 16px', borderRadius: '8px', cursor: 'pointer' }}>DRM Vault</button>
          <button onClick={() => setActiveTab('subscriptions')} style={{ background: activeTab === 'subscriptions' ? '#8B5CF6' : '#1F2937', color: '#fff', border: 'none', padding: '8px 16px', borderRadius: '8px', cursor: 'pointer' }}>SaaS Plans</button>
        </div>
      </header>

      <main style={{ marginTop: '24px' }}>
        {activeTab === 'catalog' && (
          <div style={{ background: '#111827', padding: '20px', borderRadius: '12px' }}>
            <h2>Streaming Catalog (Lossless 320kbps)</h2>
            <div style={{ padding: '12px', background: '#1F2937', borderRadius: '8px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '12px' }}>
              <div>
                <strong>Neon Skyline</strong> - RetroWave Pulse (ISRC: US-NC2-26-00101)
              </div>
              <button onClick={() => setIsPlaying(!isPlaying)} style={{ background: '#8B5CF6', color: '#fff', border: 'none', padding: '8px 16px', borderRadius: '6px', cursor: 'pointer' }}>
                {isPlaying ? 'Pause' : 'Play Audio'}
              </button>
            </div>
          </div>
        )}

        {activeTab === 'vault' && (
          <div style={{ background: '#111827', padding: '20px', borderRadius: '12px' }}>
            <h2>Copyright & Intellectual Property Rights Vault</h2>
            <p style={{ color: '#9CA3AF' }}>Certified by Google OAuth 2.0 Security • SHA-256 Proof of Ownership</p>
            <div style={{ background: '#1F2937', padding: '16px', borderRadius: '8px', marginTop: '12px' }}>
              <div style={{ color: '#10B981', fontWeight: 'bold' }}>All Rights Reserved • Alonso / Niccore Audio Labs</div>
              <div style={{ fontSize: '12px', fontFamily: 'monospace', color: '#9CA3AF', marginTop: '6px' }}>
                Hash: 8f9b32c7104d9095bc3524b01e3bfa4917d206f6ba3a649bb270183df5047bca
              </div>
            </div>
          </div>
        )}

        {activeTab === 'subscriptions' && (
          <div style={{ background: '#111827', padding: '20px', borderRadius: '12px' }}>
            <h2>SaaS Subscription Tiers</h2>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '16px', marginTop: '16px' }}>
              <div style={{ background: '#1F2937', padding: '16px', borderRadius: '8px' }}>
                <h3>Community</h3>
                <p>$0 / month</p>
                <p style={{ fontSize: '13px', color: '#9CA3AF' }}>5,000 streams • Personal playback</p>
              </div>
              <div style={{ background: '#4C1D95', padding: '16px', borderRadius: '8px', border: '1px solid #8B5CF6' }}>
                <h3>Pro Creator</h3>
                <p>$19 / month</p>
                <p style={{ fontSize: '13px', color: '#D8B4FE' }}>100,000 streams • Audio Watermarking • Commercial Sync</p>
              </div>
              <div style={{ background: '#1F2937', padding: '16px', borderRadius: '8px' }}>
                <h3>Enterprise Studio</h3>
                <p>$99 / month</p>
                <p style={{ fontSize: '13px', color: '#9CA3AF' }}>Unlimited DRM • Automated ISRC Registry • Team Seats</p>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
