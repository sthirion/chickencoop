import { useState, useRef, useEffect } from 'react';
import type { User } from '../types/User';

interface UserMenuProps {
  user: User;
  onLogout: () => void;
  onAddChicken: () => void;
  onManageBreeds: () => void;
  onAddEggRecord: () => void;
  onInviteMember?: () => void;
}

export default function UserMenu({ user, onLogout, onAddChicken, onManageBreeds, onAddEggRecord, onInviteMember }: UserMenuProps) {
  const [isOpen, setIsOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    };

    if (isOpen) {
      document.addEventListener('mousedown', handleClickOutside);
    }

    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [isOpen]);

  return (
    <div className="user-menu" ref={menuRef}>
      <button 
        className="user-menu-trigger"
        onClick={() => setIsOpen(!isOpen)}
        aria-expanded={isOpen}
        aria-haspopup="true"
      >
        <span className="user-name">{user.fullName}</span>
        <span className="menu-arrow">{isOpen ? '▲' : '▼'}</span>
      </button>
      
      {isOpen && (
        <div className="user-menu-dropdown">
          <button onClick={() => { onAddChicken(); setIsOpen(false); }}>
            🐔 Add Chicken
          </button>
          <button onClick={() => { onAddEggRecord(); setIsOpen(false); }}>
            🥚 Add Egg Record
          </button>
          <button onClick={() => { onManageBreeds(); setIsOpen(false); }}>
            📋 Manage Breeds
          </button>
          {(user.role === 'COOP_ADMIN' || user.role === 'ADMIN') && onInviteMember && (
            <button onClick={() => { onInviteMember(); setIsOpen(false); }}>
              🔗 Invite Member
            </button>
          )}
          <div className="menu-divider" />
          <button onClick={() => { onLogout(); setIsOpen(false); }} className="logout-option">
            🚪 Logout
          </button>
        </div>
      )}
    </div>
  );
}
