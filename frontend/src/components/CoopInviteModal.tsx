import { useState } from 'react';
import { coopApi } from '../services/api';
import './Auth.css';

interface CoopInviteModalProps {
  onClose: () => void;
}

export default function CoopInviteModal({ onClose }: CoopInviteModalProps) {
  const [inviteLink, setInviteLink] = useState<string | null>(null);
  const [expiresAt, setExpiresAt] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [copied, setCopied] = useState(false);

  const generate = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await coopApi.createInvite();
      setInviteLink(`${window.location.origin}?invite=${data.token}`);
      setExpiresAt(new Date(data.expiresAt).toLocaleDateString());
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Failed to create invite');
    } finally {
      setLoading(false);
    }
  };

  const copy = () => {
    if (!inviteLink) return;
    navigator.clipboard.writeText(inviteLink);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-card" onClick={e => e.stopPropagation()}>
        <h3>Invite a Member</h3>
        <p className="modal-description">
          Generate a single-use link to share with a family member.<br />
          It expires after <strong>7 days</strong> and can only be used once.
        </p>

        {!inviteLink ? (
          <button className="submit-button" onClick={generate} disabled={loading}>
            {loading ? 'Generating…' : 'Generate Invite Link'}
          </button>
        ) : (
          <div className="invite-result">
            <div className="invite-link-row">
              <input type="text" readOnly value={inviteLink} className="invite-link-input" />
              <button className="copy-button" onClick={copy}>
                {copied ? '✓ Copied!' : 'Copy'}
              </button>
            </div>
            <p className="invite-expiry">Expires: {expiresAt} — single use only</p>
          </div>
        )}

        {error && <div className="error-message">{error}</div>}

        <button className="toggle-button" style={{ marginTop: '1rem' }} onClick={onClose}>
          Close
        </button>
      </div>
    </div>
  );
}
