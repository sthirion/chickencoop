import { useState, useEffect } from 'react';
import './App.css';
import ChickenList from './components/ChickenList';
import ChickenForm from './components/ChickenForm';
import EggTracker from './components/EggTracker';
import Performance from './components/Performance';
import BreedManager from './components/BreedManager';
import BreedPerformance from './components/BreedPerformance';
import AuthForm from './components/AuthForm';
import UserMenu from './components/UserMenu';
import CoopInviteModal from './components/CoopInviteModal';
import type { Chicken } from './types/Chicken';
import { authService } from './services/authService';
import { coopApi, setActiveCoopId } from './services/api';

type Page = 'home' | 'performance' | 'breeds' | 'breed-performance';
type Theme = 'light' | 'dark' | 'system';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(authService.isAuthenticated());
  const [selectedChicken, setSelectedChicken] = useState<Chicken | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [showInviteModal, setShowInviteModal] = useState(false);
  const [coops, setCoops] = useState<{ id: number; name: string }[]>([]);
  const [selectedCoopId, setSelectedCoopId] = useState<number | undefined>(undefined);
  const [refresh, setRefresh] = useState(false);
  const [currentPage, setCurrentPage] = useState<Page>('home');
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [theme, setTheme] = useState<Theme>(() => {
    const saved = localStorage.getItem('theme');
    return (saved as Theme) || 'system';
  });

  useEffect(() => {
    const applyTheme = () => {
      let effectiveTheme: 'light' | 'dark' = 'light';
      
      if (theme === 'system') {
        effectiveTheme = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
      } else {
        effectiveTheme = theme;
      }
      
      document.documentElement.setAttribute('data-theme', effectiveTheme);
    };

    applyTheme();
    localStorage.setItem('theme', theme);

    // Listen for system theme changes
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
    const handleChange = () => {
      if (theme === 'system') {
        applyTheme();
      }
    };
    
    mediaQuery.addEventListener('change', handleChange);
    return () => mediaQuery.removeEventListener('change', handleChange);
  }, [theme]);

  // Close mobile menu when clicking outside
  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      const target = event.target as HTMLElement;
      if (mobileMenuOpen && !target.closest('.main-nav') && !target.closest('.hamburger-menu')) {
        setMobileMenuOpen(false);
      }
    };

    document.addEventListener('click', handleClickOutside);
    return () => document.removeEventListener('click', handleClickOutside);
  }, [mobileMenuOpen]);

  const handleAuthSuccess = () => {
    setIsAuthenticated(true);
  };

  // Load coops for ADMIN and default to first coop
  useEffect(() => {
    if (!isAuthenticated) return;
    if (user?.role !== 'ADMIN') return;
    coopApi.listCoops().then(list => {
      setCoops(list);
      if (list.length > 0 && selectedCoopId === undefined) {
        const firstId = list[0].id;
        setSelectedCoopId(firstId);
        setActiveCoopId(firstId);
      }
    });
  }, [isAuthenticated]);

  const handleLogout = () => {
    authService.clearAuth();
    setIsAuthenticated(false);
    setCurrentPage('home');
    setActiveCoopId(undefined);
    setSelectedCoopId(undefined);
    setCoops([]);
  };

  const handleEdit = (chicken: Chicken) => {
    setSelectedChicken(chicken);
    setShowForm(true);
  };

  const handleSave = () => {
    setShowForm(false);
    setSelectedChicken(null);
    setRefresh(!refresh);
  };

  const handleCancel = () => {
    setShowForm(false);
    setSelectedChicken(null);
  };

  const handleAddNew = () => {
    if (!isAuthenticated) {
      setShowForm(true);
      return;
    }
    setSelectedChicken(null);
    setShowForm(true);
  };

  const user = authService.getUser();

  const handleCoopChange = (coopId: number) => {
    setSelectedCoopId(coopId);
    setActiveCoopId(coopId);
    setRefresh(r => !r);
  };

  return (
    <div className="app">
      <header>
        <div className="header-content">
          <div>
            {isAuthenticated ? (() => {
              const coopName = user?.role === 'ADMIN'
                ? (coops.find(c => c.id === selectedCoopId)?.name ?? 'Chicken Coop')
                : (user?.coopName ?? 'Chicken Coop');
              return <h1>🐔 {coopName} Manager</h1>;
            })() : (
              <>
                <h1>🐔 Chicken Coop Manager</h1>
                <p>Track your chickens and their daily egg production</p>
              </>
            )}
          </div>
          <div className="header-actions">
            {isAuthenticated ? (
              <UserMenu 
                user={user!}
                onLogout={handleLogout}
                onAddChicken={() => {
                  setCurrentPage('home');
                  handleAddNew();
                }}
                onManageBreeds={() => {
                  setCurrentPage('breeds');
                }}
                onAddEggRecord={() => {
                  setCurrentPage('home');
                }}
                onInviteMember={() => setShowInviteModal(true)}
              />
            ) : (
              <button className="logout-button" onClick={() => {
                setShowForm(true);
                setCurrentPage('home');
              }}>
                Login
              </button>
            )}
            {isAuthenticated && user?.role === 'ADMIN' && coops.length > 0 && (
              <div className="coop-selector">
                <label htmlFor="coop-select">Coop:</label>
                <select
                  id="coop-select"
                  value={selectedCoopId ?? ''}
                  onChange={e => handleCoopChange(Number(e.target.value))}
                  className="theme-dropdown"
                >
                  {coops.map(c => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </div>
            )}
            <div className="theme-selector">
              <label htmlFor="theme-select">Theme:</label>
              <select 
                id="theme-select"
                value={theme} 
                onChange={(e) => setTheme(e.target.value as Theme)}
                className="theme-dropdown"
              >
                <option value="system">System</option>
                <option value="light">Light</option>
                <option value="dark">Dark</option>
              </select>
            </div>
          </div>
        </div>
        <button 
          className="hamburger-menu"
          onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          aria-label="Toggle menu"
        >
          <span className={mobileMenuOpen ? 'open' : ''}></span>
          <span className={mobileMenuOpen ? 'open' : ''}></span>
          <span className={mobileMenuOpen ? 'open' : ''}></span>
        </button>
        <nav className={`main-nav ${mobileMenuOpen ? 'mobile-open' : ''}`}>
          <button 
            className={`nav-button ${currentPage === 'home' ? 'active' : ''}`}
            onClick={() => {
              setCurrentPage('home');
              setMobileMenuOpen(false);
            }}
          >
            Home
          </button>
          <button 
            className={`nav-button ${currentPage === 'performance' ? 'active' : ''}`}
            onClick={() => {
              setCurrentPage('performance');
              setMobileMenuOpen(false);
            }}
          >
            Performance
          </button>
          <button 
            className={`nav-button ${currentPage === 'breed-performance' ? 'active' : ''}`}
            onClick={() => {
              setCurrentPage('breed-performance');
              setMobileMenuOpen(false);
            }}
          >
            Breed Performance
          </button>
          <button 
            className={`nav-button ${currentPage === 'breeds' ? 'active' : ''}`}
            onClick={() => {
              setCurrentPage('breeds');
              setMobileMenuOpen(false);
            }}
          >
            Breeds
          </button>
        </nav>
      </header>
      
      <main className={!isAuthenticated ? '' : currentPage === 'home' ? 'home-layout' : ''}>
        {!isAuthenticated ? (
          new URLSearchParams(window.location.search).has('invite') ? (
            <AuthForm onSuccess={handleAuthSuccess} inline />
          ) : (
          <div className="landing-page">
            <div className="landing-hero">
              <h2>Your flock, always in check.</h2>
              <p className="landing-tagline">
                The all-in-one app for backyard chicken keepers — track your hens,
                log daily egg production, and understand your flock like never before.
              </p>
              <ul className="landing-features">
                <li>🐔 Manage individual chickens with breed &amp; health notes</li>
                <li>🥚 Log daily egg production per hen</li>
                <li>📈 Visualize flock performance over time</li>
                <li>🧬 Compare egg yields across breeds</li>
              </ul>
              <div className="landing-ctas">
                <div className="invite-cta">
                  <span>Joining a coop?</span>
                  <strong>Your coop admin will send you an invite link — just click it to register directly.</strong>
                </div>
                <div className="invite-cta own-coop-cta">
                  <span>Want your own coop?</span>
                  <strong>
                    Email <a href="mailto:chickencoop@thirion.org">chickencoop@thirion.org</a> with your name and coop name — we'll set you up as admin.
                  </strong>
                </div>
              </div>
            </div>
            <AuthForm onSuccess={handleAuthSuccess} inline />
          </div>
          )
        ) : currentPage === 'performance' ? (
          <Performance />
        ) : currentPage === 'breed-performance' ? (
          <BreedPerformance />
        ) : currentPage === 'breeds' ? (
          <BreedManager />
        ) : (
          <>
                <div className="section">
                  {!showForm && (
                    <button className="add-button" onClick={handleAddNew}>
                      Add New Chicken
                    </button>
                  )}
                  
                  {showForm ? (
                    <ChickenForm
                      chicken={selectedChicken}
                      onSave={handleSave}
                      onCancel={handleCancel}
                    />
                  ) : (
                    <ChickenList onEdit={handleEdit} refresh={refresh} />
                  )}
                </div>

            <div className="section">
              <EggTracker refresh={refresh} />
            </div>
          </>
        )}
      </main>
      {showInviteModal && <CoopInviteModal onClose={() => setShowInviteModal(false)} />}
      <footer className="site-credit">
        <p>&copy; {new Date().getFullYear()} <a href="https://sventhirion.com" target="_blank" rel="noopener">Sven Thirion</a></p>
      </footer>
    </div>
  );
}

export default App;
