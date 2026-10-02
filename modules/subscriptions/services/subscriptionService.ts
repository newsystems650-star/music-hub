export interface SubscriptionPlan {
  id: string;
  name: string;
  monthlyPriceUsd: number;
  maxStreamsPerMonth: number;
  losslessAudioAllowed: boolean;
  drmWatermarkingAllowed: boolean;
  maxTeamSeats: number;
}

export const SAAS_PLANS: Record<string, SubscriptionPlan> = {
  COMMUNITY_FREE: {
    id: 'plan_free',
    name: 'Community Free',
    monthlyPriceUsd: 0,
    maxStreamsPerMonth: 5_000,
    losslessAudioAllowed: false,
    drmWatermarkingAllowed: false,
    maxTeamSeats: 1,
  },
  PRO_CREATOR: {
    id: 'plan_pro',
    name: 'Pro Creator',
    monthlyPriceUsd: 19,
    maxStreamsPerMonth: 100_000,
    losslessAudioAllowed: true,
    drmWatermarkingAllowed: true,
    maxTeamSeats: 5,
  },
  ENTERPRISE_STUDIO: {
    id: 'plan_enterprise',
    name: 'Enterprise Studio',
    monthlyPriceUsd: 99,
    maxStreamsPerMonth: 2_000_000,
    losslessAudioAllowed: true,
    drmWatermarkingAllowed: true,
    maxTeamSeats: 50,
  },
};

export class SubscriptionService {
  static getPlan(tier: string): SubscriptionPlan {
    return SAAS_PLANS[tier] || SAAS_PLANS.COMMUNITY_FREE;
  }
}
