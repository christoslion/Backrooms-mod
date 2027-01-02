package io.github.backrooms.level0.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of every creature. Parts are found by name, see {@link CreatureModel}. */
final class CreatureShapes {
    static LayerDefinition smiler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 2.0F, 0.2094F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-5.0F, -9.0F, -4.0F, 10.0F, 9.0F, 7.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 5.0F, 1.0F, 0.0F, 0.0F, -0.1745F));
        armL.addOrReplaceChild("arm_l2", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.8727F, 0.0F, 0.4363F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 5.0F, 1.0F, 0.0F, 0.0F, 0.1745F));
        armR.addOrReplaceChild("arm_r2", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.8727F, 0.0F, -0.4363F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(2.0F, 14.0F, 3.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(-2.0F, 14.0F, 3.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hound() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 6.0F, 14.0F)
                .texOffs(44, 0).addBox(-1.0F, -4.0F, -5.0F, 2.0F, 1.0F, 12.0F),
                PartPose.offset(0.0F, 11.0F, -1.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 6.0F)
                .texOffs(98, 0).addBox(-4.0F, -5.0F, -5.5F, 8.0F, 2.0F, 6.5F)
                .texOffs(0, 20).addBox(-4.0F, -4.0F, -5.0F, 1.0F, 9.0F, 5.5F)
                .texOffs(14, 20).addBox(3.0F, -4.0F, -5.0F, 1.0F, 9.0F, 5.5F)
                .texOffs(28, 20).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 10.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, -7.0F, 0.2443F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(46, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 12.0F, 3.0F)
                .texOffs(56, 20).addBox(-1.5F, 11.0F, -4.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(3.0F, 12.0F, -5.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(68, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 12.0F, 3.0F)
                .texOffs(78, 20).addBox(-1.5F, 11.0F, -4.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(-3.0F, 12.0F, -5.0F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(90, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 12.0F, 3.0F),
                PartPose.offset(3.0F, 12.0F, 6.0F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(100, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 12.0F, 3.0F),
                PartPose.offset(-3.0F, 12.0F, 6.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition clump() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 11.0F, 12.0F)
                .texOffs(48, 0).addBox(-4.0F, -7.0F, -3.0F, 7.0F, 3.0F, 7.0F)
                .texOffs(76, 0).addBox(-3.0F, -1.0F, -7.0F, 6.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        root.addOrReplaceChild("limb0", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(102, 0).addBox(-2.0F, 9.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, 17.0F, 0.0F, 0.0F, 0.0F, -2.531F));
        root.addOrReplaceChild("limb1", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F)
                .texOffs(12, 23).addBox(-2.0F, 13.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(3.1F, 17.0F, 2.6F, 0.0F, -0.6981F, -1.92F));
        root.addOrReplaceChild("limb2", CubeListBuilder.create()
                .texOffs(28, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(40, 23).addBox(-2.0F, 10.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.7F, 17.0F, 3.9F, 0.0F, -1.396F, -1.222F));
        root.addOrReplaceChild("limb3", CubeListBuilder.create()
                .texOffs(56, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F)
                .texOffs(68, 23).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 17.0F, 3.5F, 0.0F, -2.094F, -2.793F));
        root.addOrReplaceChild("limb4", CubeListBuilder.create()
                .texOffs(84, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F)
                .texOffs(96, 23).addBox(-2.0F, 16.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-3.8F, 17.0F, 1.4F, 0.0F, -2.793F, -1.571F));
        root.addOrReplaceChild("limb5", CubeListBuilder.create()
                .texOffs(112, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 11.0F, 3.0F)
                .texOffs(0, 42).addBox(-2.0F, 11.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-3.8F, 17.0F, -1.4F, 0.0F, -3.491F, -0.9599F));
        root.addOrReplaceChild("limb6", CubeListBuilder.create()
                .texOffs(16, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F)
                .texOffs(28, 42).addBox(-2.0F, 9.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(-2.0F, 17.0F, -3.5F, 0.0F, -4.189F, -2.269F));
        root.addOrReplaceChild("limb7", CubeListBuilder.create()
                .texOffs(44, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(56, 42).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.7F, 17.0F, -3.9F, 0.0F, -4.887F, -1.396F));
        root.addOrReplaceChild("limb8", CubeListBuilder.create()
                .texOffs(72, 42).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F)
                .texOffs(84, 42).addBox(-2.0F, 10.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(3.1F, 17.0F, -2.6F, 0.0F, -5.585F, -1.745F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition deathmoth() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 8.0F)
                .texOffs(22, 0).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 11).addBox(0.0F, 0.0F, -4.0F, 9.0F, 0.5F, 8.0F),
                PartPose.offset(1.0F, 19.0F, -1.0F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-9.0F, 0.0F, -4.0F, 9.0F, 0.5F, 8.0F),
                PartPose.offset(-1.0F, 19.0F, -1.0F));
        root.addOrReplaceChild("antenna_l", CubeListBuilder.create()
                .texOffs(34, 20).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 0.5F, 4.0F),
                PartPose.offsetAndRotation(1.0F, 18.0F, -5.0F, -0.5236F, -0.3491F, 0.0F));
        root.addOrReplaceChild("antenna_r", CubeListBuilder.create()
                .texOffs(44, 20).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 0.5F, 4.0F),
                PartPose.offsetAndRotation(-1.0F, 18.0F, -5.0F, -0.5236F, 0.3491F, 0.0F));
        root.addOrReplaceChild("legs", CubeListBuilder.create()
                .texOffs(54, 20).addBox(-2.0F, 0.0F, -2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(58, 20).addBox(1.0F, 0.0F, -2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(0, 29).addBox(-2.0F, 0.0F, 1.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(4, 29).addBox(1.0F, 0.0F, 1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 21.5F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition skinStealer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(4.0F, -0.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-4.0F, -0.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(2.0F, 11.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(-2.0F, 11.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition wretch() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 11.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, 3.0F, -1.08F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(4.0F, 3.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-4.0F, 3.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition duller() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0.0F, -1.5F, 7.0F, 15.0F, 3.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(44, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 27.0F, 2.0F),
                PartPose.offset(3.5F, -7.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 27.0F, 2.0F),
                PartPose.offset(-3.5F, -7.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F),
                PartPose.offset(1.0F, 6.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F),
                PartPose.offset(-1.0F, 6.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition theDrowned() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 12.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 2.0F, -0.36F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(5.0F, 2.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(-5.0F, 2.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition automaton() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 10.0F, 6.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(5.0F, 5.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-5.0F, 5.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(2.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(-2.0F, 14.0F, 0.0F));
        head.addOrReplaceChild("antenna", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition window() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0.0F, -1.5F, 7.0F, 13.0F, 3.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(48, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offset(3.5F, -2.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offset(-3.5F, -2.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(1.5F, 9.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-1.5F, 9.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition survivor() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("pack", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 9.0F, 4.0F),
                PartPose.offset(0.0F, 1.0F, 2.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition guard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0.0F, -2.0F, 9.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(4.5F, 1.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-4.5F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 4.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("gun", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.0F, -1.0F, -10.0F, 2.0F, 2.0F, 13.0F)
                .texOffs(66, 16).addBox(-0.5F, 1.0F, -3.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offset(-2.0F, 9.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition bellhop() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F),
                PartPose.offset(0.0F, -1.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -1.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(4.0F, 0.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(-4.0F, 0.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(24, 17).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(-1.5F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition croupier() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0.0F, -2.0F, 9.0F, 13.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(4.5F, 1.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(-4.5F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));
        armL.addOrReplaceChild("dice", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(1.5F, 12.0F, 0.0F));
        body.addOrReplaceChild("tie", CubeListBuilder.create()
                .texOffs(16, 17).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -2.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition faceling() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition archivist() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 16.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 17.0F, 8.0F),
                PartPose.offset(0.0F, 7.0F, 1.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 10.0F, 8.0F)
                .texOffs(104, 0).addBox(-2.5F, -7.0F, -4.4F, 5.0F, 7.0F, 1.0F),
                PartPose.offset(0.0F, -7.0F, -3.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(0, 25).addBox(0.0F, -1.0F, -2.0F, 4.0F, 18.0F, 4.0F)
                .texOffs(16, 25).addBox(1.0F, 17.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, -5.0F, -1.0F, -0.6109F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(24, 25).addBox(-4.0F, -1.0F, -2.0F, 4.0F, 18.0F, 4.0F)
                .texOffs(40, 25).addBox(-3.0F, 17.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, -5.0F, -1.0F, -0.6109F, 0.0F, 0.0F));
        body.addOrReplaceChild("tome", CubeListBuilder.create()
                .texOffs(48, 25).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 6.0F, 3.0F),
                PartPose.offset(0.0F, 9.0F, -3.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition argosSentinel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, 0.0F, -3.5F, 12.0F, 15.0F, 7.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(70, 0).addBox(0.0F, -1.5F, -2.5F, 5.0F, 16.0F, 5.0F),
                PartPose.offset(6.0F, -2.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-5.0F, -1.5F, -2.5F, 5.0F, 16.0F, 5.0F),
                PartPose.offset(-6.0F, -2.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 13.0F, 5.0F),
                PartPose.offset(2.5F, 11.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(20, 22).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 13.0F, 5.0F),
                PartPose.offset(-2.5F, 11.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(40, 22).addBox(-0.5F, -4.0F, -4.0F, 1.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        armR.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(58, 22).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(66, 22).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 1.0F, 3.0F)
                .texOffs(84, 22).addBox(-1.0F, -27.0F, -0.5F, 2.0F, 22.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 13.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
        armL.addOrReplaceChild("pad_l", CubeListBuilder.create()
                .texOffs(90, 22).addBox(-0.5F, -3.0F, -3.5F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("pad_r", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-5.5F, -3.0F, -3.5F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private CreatureShapes() {}
}
