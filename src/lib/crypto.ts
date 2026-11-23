import crypto from 'node:crypto';

const AUDIO_ENCRYPTION_KEY = crypto
  .createHash('sha256')
  .update(process.env.GOSAFE_AES_SECRET || 'gojek-gosafe-r2.1-aes256-uupdp-key')
  .digest();

export interface EncryptedAudioArtifact {
  algorithm: 'AES-256-GCM';
  cipherHash: string;
  ivHex: string;
  authTagHex: string;
  retentionUntilIso: string;
}

/**
 * Encrypts cabin audio chunk metadata/bytes with AES-256-GCM and returns a
 * verifiable SHA-256 cipher hash + 30-day UU PDP retention deadline.
 */
export function encryptAudioChunkAes256(samplePayload: string): EncryptedAudioArtifact {
  const iv = crypto.randomBytes(12);
  const cipher = crypto.createCipheriv('aes-256-gcm', AUDIO_ENCRYPTION_KEY, iv);
  const encrypted = Buffer.concat([
    cipher.update(samplePayload, 'utf8'),
    cipher.final(),
  ]);
  const authTag = cipher.getAuthTag();
  const cipherHash = crypto
    .createHash('sha256')
    .update(Buffer.concat([iv, authTag, encrypted]))
    .digest('hex');

  const retentionDate = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000);

  return {
    algorithm: 'AES-256-GCM',
    cipherHash,
    ivHex: iv.toString('hex'),
    authTagHex: authTag.toString('hex'),
    retentionUntilIso: retentionDate.toISOString(),
  };
}

export function maskPhoneNumber(phone: string): string {
  const cleaned = phone.trim();
  if (cleaned.length <= 6) return '****';
  return `${cleaned.slice(0, 6)}-****-${cleaned.slice(-4)}`;
}

export function maskPassengerName(fullName: string): string {
  const parts = fullName.trim().split(/\s+/);
  if (parts.length <= 1) return parts[0] || 'Penumpang';
  return `${parts[0]} ${parts[1][0].toUpperCase()}.`;
}
