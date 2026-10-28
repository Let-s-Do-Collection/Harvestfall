package net.satisfy.harvestfall.client.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class StrawlurkerPoses {
    static final float JUMP_LENGTH = 1.5F;

    static final Pose.Channel[] JUMP = {
            Pose.Channel.rotation("waist", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.25F, 1.5F}, new float[]{22.5F, 0.0F, 0.0F, 22.5F, 22.5F, 2.33F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.position("waist", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.25F, 1.5F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{9.0F, -11.0F, -11.0F, 4.0F, 4.0F, 2.82F, 0.0F}, new float[]{1.0F, 0.0F, 0.0F, -1.0F, -1.0F, 0.45F, 0.0F}, null),
            Pose.Channel.position("Body", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.5F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("head", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.25F, 1.5F}, new float[]{25.0F, 0.0F, 0.0F, -15.0F, -15.0F, 1.78F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.position("head", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.5F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("LeftLeg", new float[]{0.0F, 0.2083F, 0.375F, 0.7083F, 1.0F, 1.25F, 1.5F}, new float[]{0.0F, 0.0F, 0.0F, 20.8008F, 20.8008F, -1.1008F, 0.0F}, new float[]{0.0F, -25.0F, -25.0F, -32.1523F, -32.1523F, -16.1863F, 0.0F}, new float[]{0.0F, -12.5F, -12.5F, -11.2381F, -11.2381F, -5.4418F, 0.0F}, null),
            Pose.Channel.position("LeftLeg", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.5F}, new float[]{0.0F, 1.0F, 1.0F, 2.0F, 2.0F, 0.0F}, new float[]{-9.0F, 0.0F, 0.0F, -3.0F, -3.0F, 0.0F}, new float[]{-3.0F, 0.0F, 0.0F, -3.0F, -3.0F, 0.0F}, null),
            Pose.Channel.rotation("RightLeg", new float[]{0.0F, 0.2083F, 0.5F, 0.7083F, 1.0F, 1.25F, 1.5F}, new float[]{0.0F, 0.0F, 0.0F, -17.5F, -17.5F, 7.9096F, 0.0F}, new float[]{0.0F, 10.0F, 10.0F, 0.0F, 0.0F, -0.5735F, 0.0F}, new float[]{0.0F, 10.0F, 10.0F, 0.0F, 0.0F, -0.5735F, 0.0F}, null),
            Pose.Channel.position("RightLeg", new float[]{0.0F, 0.2083F, 0.4583F, 0.7083F, 1.0F, 1.25F, 1.5F}, new float[]{0.0F, -1.0F, -1.0F, -2.0F, -2.0F, -1.04F, 0.0F}, new float[]{-9.0F, 0.0F, 0.0F, -5.0F, -5.0F, -3.74F, 0.0F}, new float[]{-3.0F, 0.0F, 0.0F, -3.0F, -3.0F, -1.64F, 0.0F}, null),
            Pose.Channel.rotation("RightArm", new float[]{0.0F, 0.2083F, 0.5F, 0.8333F, 1.125F, 1.5F}, new float[]{-101.3805F, -160.7434F, -31.0028F, 0.0F, -20.0F, 0.0F}, new float[]{-54.403F, 11.8655F, 16.4482F, 0.0F, 0.0F, 0.0F}, new float[]{71.1169F, -30.4801F, 108.7826F, 30.0F, 30.0F, 0.0F}, null),
            Pose.Channel.rotation("LeftArm", new float[]{0.0F, 0.2083F, 0.5417F, 0.8333F, 1.125F, 1.5F}, new float[]{-101.3805F, -160.7434F, -31.0028F, 0.0F, -27.5F, 0.0F}, new float[]{54.403F, -11.8655F, -16.4482F, 0.0F, 0.0F, 0.0F}, new float[]{-71.1169F, 30.4801F, -108.7826F, -37.5F, -37.5F, 0.0F}, null)
    };

    static final float ATTACK_LENGTH = 0.75F;

    static final Pose.Channel[] ATTACK = {
            Pose.Channel.rotation("waist", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 50.0F, 50.0F, -50.0F, -50.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("head", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, -40.0F, -40.0F, 40.0F, 40.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("LeftLeg", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, 6.4801F, 6.4801F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, -52.2168F, -52.2168F, -22.5F, -22.5F, 0.0F}, new float[]{0.0F, -8.1783F, -8.1783F, -5.0F, -5.0F, 0.0F}, null),
            Pose.Channel.rotation("RightLeg", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 32.5F, 32.5F, 22.5F, 22.5F, 0.0F}, new float[]{0.0F, 15.0F, 15.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("RightArm", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, -108.9275F, -108.9275F, -42.6215F, -42.62F, 0.0F}, new float[]{0.0F, -31.4803F, -31.4803F, 10.4737F, 10.47F, 0.0F}, new float[]{0.0F, 47.2195F, 47.2195F, 61.4588F, 61.46F, 0.0F}, null),
            Pose.Channel.position("RightArm", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, -3.0F, -3.0F, -1.7208F, -1.72F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.4266F, 0.43F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, -2.4201F, -2.42F, 0.0F}, null),
            Pose.Channel.rotation("LeftArm", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, -70.8175F, -70.8175F, -70.82F, -70.82F, 0.0F}, new float[]{0.0F, 23.7695F, 23.7695F, -23.77F, -23.77F, 0.0F}, new float[]{0.0F, 7.9821F, 7.9821F, -7.98F, -7.98F, 0.0F}, null),
            Pose.Channel.position("LeftArm", new float[]{0.0F, 0.125F, 0.25F, 0.375F, 0.5F, 0.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 2.0F, 2.0F, 2.0F, 2.0F, 0.0F}, new float[]{0.0F, 2.0F, 2.0F, 2.0F, 2.0F, 0.0F}, null)
    };

    static final float CRITICAL_ATTACK_LENGTH = 1.75F;

    static final Pose.Channel[] CRITICAL_ATTACK = {
            Pose.Channel.rotation("waist", new float[]{0.0F, 0.25F, 0.5F, 0.85F, 1.15F, 1.4F, 1.75F}, new float[]{0.0F, 25.13F, 25.13F, 20.0F, 0.0F, 36.7217F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 50.0F, -44.6574F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -12.5057F, 0.0F}, null),
            Pose.Channel.position("waist", new float[]{0.0F, 0.25F, 0.5F, 1.0F, 1.5F, 1.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 2.3642F, 0.0F}, new float[]{0.0F, 5.11F, 5.11F, -12.0F, 2.734F, 0.0F}, new float[]{0.0F, -1.15F, -1.15F, 0.0F, -1.9838F, 0.0F}, null),
            Pose.Channel.position("Body", new float[]{0.0F, 0.25F, 0.5F, 1.0F, 1.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("head", new float[]{0.0F, 0.25F, 0.5F, 0.85F, 1.15F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, -16.93F, -16.93F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, -40.0F, -40.0F, 40.0F, 40.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.position("head", new float[]{0.0F, 0.25F, 0.5F, 1.0F, 1.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("LeftLeg", new float[]{0.0F, 0.25F, 0.5F, 1.0F, 1.15F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, 23.41F, 23.41F, 0.0F, 6.4801F, 6.4801F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, -33.49F, -33.49F, 0.0F, -52.2168F, -52.2168F, -22.5F, -22.5F, 0.0F}, new float[]{0.0F, -11.45F, -11.45F, 0.0F, -8.1783F, -8.1783F, -5.0F, -5.0F, 0.0F}, null),
            Pose.Channel.position("LeftLeg", new float[]{0.0F, 0.25F, 0.5F, 1.0F, 1.75F}, new float[]{0.0F, 2.17F, 2.17F, 0.0F, 0.0F}, new float[]{0.0F, -3.37F, -3.37F, 0.0F, 0.0F}, new float[]{0.0F, -3.37F, -3.37F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("RightLeg", new float[]{0.0F, 0.25F, 0.5F, 0.65F, 1.15F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, -20.06F, -20.06F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, -0.67F, -0.67F, 0.0F, 32.5F, 32.5F, 22.5F, 22.5F, 0.0F}, new float[]{0.0F, -0.67F, -0.67F, 0.0F, 15.0F, 15.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.position("RightLeg", new float[]{0.0F, 0.25F, 0.5F, 1.0F, 1.5F, 1.75F}, new float[]{0.0F, -2.12F, -2.12F, 0.0F, -1.2907F, 0.0F}, new float[]{0.0F, -5.42F, -5.42F, 0.0F, -3.4F, 0.0F}, new float[]{0.0F, -3.28F, -3.28F, 0.0F, -3.3355F, 0.0F}, null),
            Pose.Channel.rotation("RightArm", new float[]{0.0F, 0.25F, 0.5F, 0.75F, 1.1F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, -108.9275F, -108.9275F, -42.6215F, -42.62F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, -31.4803F, -31.4803F, 10.4737F, 10.47F, 0.0F}, new float[]{0.0F, 30.0F, 30.0F, 0.0F, 47.2195F, 47.2195F, 61.4588F, 61.46F, 0.0F}, null),
            Pose.Channel.position("RightArm", new float[]{0.0F, 0.85F, 1.15F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, 0.0F, -3.0F, -3.0F, -1.7208F, -1.72F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.4266F, 0.43F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, -2.4201F, -2.42F, 0.0F}, null),
            Pose.Channel.rotation("LeftArm", new float[]{0.0F, 0.25F, 0.5F, 0.8F, 1.15F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, -70.8175F, -70.8175F, -70.82F, -70.82F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 23.7695F, 23.7695F, -23.77F, -23.77F, 0.0F}, new float[]{0.0F, -37.5F, -37.5F, 0.0F, 7.9821F, 7.9821F, -7.98F, -7.98F, 0.0F}, null),
            Pose.Channel.position("LeftArm", new float[]{0.0F, 1.0F, 1.15F, 1.25F, 1.4F, 1.5F, 1.75F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 2.0F, 2.0F, 2.0F, 2.0F, 0.0F}, new float[]{0.0F, 0.0F, 2.0F, 2.0F, 2.0F, 2.0F, 0.0F}, null)
    };

    static final float IDLE_LENGTH = 2.0F;

    static final Pose.Channel[] IDLE = {
            Pose.Channel.position("waist", new float[]{0.0F, 1.0F, 2.0F}, new float[]{0.0F, 0.0F, 0.0F}, new float[]{0.0F, 1.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("head", new float[]{0.0F, 0.5F, 1.25F, 2.0F}, new float[]{0.0F, -3.0F, 5.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F}, null),
            Pose.Channel.rotation("LeftLeg", new float[]{0.0F}, new float[]{0.0F}, new float[]{-25.0F}, new float[]{0.0F}, null),
            Pose.Channel.position("LeftLeg", new float[]{0.0F, 1.0F, 2.0F}, new float[]{0.9063F, 0.91F, 0.91F}, new float[]{0.0F, -1.0F, 0.0F}, new float[]{0.4226F, 0.42F, 0.42F}, null),
            Pose.Channel.rotation("RightLeg", new float[]{0.0F}, new float[]{0.0F}, new float[]{12.5F}, new float[]{0.0F}, null),
            Pose.Channel.position("RightLeg", new float[]{0.0F, 1.0F, 2.0F}, new float[]{-0.2164F, -0.22F, -0.22F}, new float[]{0.0F, -1.0F, 0.0F}, new float[]{-0.9763F, -0.98F, -0.98F}, null),
            Pose.Channel.rotation("RightArm", new float[]{0.0F, 0.8333F, 2.0F}, new float[]{0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F}, new float[]{0.0F, 7.5F, 0.0F}, null),
            Pose.Channel.rotation("LeftArm", new float[]{0.0F, 0.8333F, 2.0F}, new float[]{0.0F, 0.0F, 0.0F}, new float[]{0.0F, 0.0F, 0.0F}, new float[]{0.0F, -10.0F, 0.0F}, null)
    };

    static final float WALK_LENGTH = 1.0F;

    static final Pose.Channel[] WALK = {
            Pose.Channel.rotation("waist", new float[]{0.0F, 0.25F, 0.5F, 0.75F, 1.0F}, new float[]{10.0374F, 5.0F, 10.0374F, 5.0F, 10.0374F}, new float[]{4.9238F, 0.0F, -4.9238F, 0.0F, 4.9238F}, new float[]{0.8704F, 0.0F, -0.8704F, 0.0F, 0.8704F}, null),
            Pose.Channel.position("waist", new float[]{0.0F, 0.25F, 0.5F, 0.75F, 1.0F}, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, new float[]{1.1585F, 0.1752F, 1.16F, 0.1752F, 1.16F}, new float[]{-0.8112F, -0.9836F, -0.81F, -0.9836F, -0.81F}, null),
            Pose.Channel.rotation("head", new float[]{0.0F, 0.5F, 1.0F}, new float[]{-2.5095F, -2.5095F, -2.5095F}, new float[]{-4.9952F, 4.9952F, -4.9952F}, new float[]{0.2187F, -0.2187F, 0.2187F}, null),
            Pose.Channel.rotation("LeftLeg", new float[]{0.0F, 0.5F, 1.0F}, new float[]{-22.374F, 17.5F, -22.37F}, new float[]{-1.2532F, -12.5F, -1.25F}, new float[]{-1.5095F, 0.0F, -1.51F}, null),
            Pose.Channel.position("LeftLeg", new float[]{0.0F, 0.5F, 1.0F}, new float[]{-0.0067F, -0.1964F, -0.01F}, new float[]{-1.5223F, -0.6014F, -1.52F}, new float[]{-1.5277F, 0.8859F, -1.53F}, null),
            Pose.Channel.rotation("RightLeg", new float[]{0.0F, 0.5F, 1.0F}, new float[]{17.5F, -22.374F, 17.5F}, new float[]{12.5F, 1.2532F, 12.5F}, new float[]{0.0F, 1.5095F, 0.0F}, null),
            Pose.Channel.position("RightLeg", new float[]{0.0F, 0.5F, 1.0F}, new float[]{0.1964F, 0.0067F, 0.2F}, new float[]{-0.6014F, -1.5223F, -0.6F}, new float[]{0.8859F, -1.5277F, 0.89F}, null),
            Pose.Channel.rotation("RightArm", new float[]{0.0F, 0.5F, 1.0F}, new float[]{-27.1423F, 15.2528F, -27.14F}, new float[]{4.599F, 14.3353F, 4.6F}, new float[]{8.8893F, 14.2078F, 8.89F}, null),
            Pose.Channel.rotation("LeftArm", new float[]{0.0F, 0.5F, 1.0F}, new float[]{15.2528F, -27.1423F, 15.2528F}, new float[]{-14.3353F, -4.599F, -14.3353F}, new float[]{-14.2078F, -8.8893F, -14.2078F}, null)
    };

    private StrawlurkerPoses() {
    }
}
