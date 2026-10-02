import * as crypto from 'crypto';

export interface LicenseRequest {
  trackId: string;
  title: string;
  artist: string;
  ownerEmail: string;
  companyName: string;
  licenseType: string;
}

export class LicensingService {
  static issueCopyrightCertificate(req: LicenseRequest) {
    const isrc = `US-NC2-26-${Math.floor(10000 + Math.random() * 90000)}`;
    const rawData = `${req.trackId}:${req.ownerEmail}:${isrc}:${Date.now()}`;
    const signatureHash = crypto.createHash('sha256').update(rawData).digest('hex');

    return {
      certificateId: `cert_${crypto.randomBytes(6).toString('hex')}`,
      trackId: req.trackId,
      title: req.title,
      artist: req.artist,
      ownerEmail: req.ownerEmail,
      company: req.companyName,
      isrcCode: isrc,
      licenseType: req.licenseType,
      signatureHash,
      watermarkDrm: true,
      issuedAt: new Date().toISOString(),
      blockchainProof: `0x${crypto.randomBytes(32).toString('hex')}`,
    };
  }
}
