package br.org.maosemacao.domain.campanhas.gestaocampanha;

import java.util.List;

public interface CampaignRepository {
    Campaign lockCampaign(long id);
    Campaign saveCampaign(Campaign campaign);
    List<Need> needs();
    Need saveNeed(Need need);
}
