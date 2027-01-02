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

    static LayerDefinition mimicry() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 15.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -5.0F, -0.84F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(50, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 20.0F, 2.0F),
                PartPose.offset(3.5F, -4.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 20.0F, 2.0F),
                PartPose.offset(-3.5F, -4.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(1.5F, 9.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-1.5F, 9.0F, 0.0F));
        head.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -2.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition neonLady() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 12.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(42, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offset(3.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offset(-3.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(1.5F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(-1.5F, 12.0F, 0.0F));
        body.addOrReplaceChild("gown", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-4.5F, 0.0F, -3.5F, 9.0F, 10.0F, 7.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("hairb", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 14.0F, 2.0F),
                PartPose.offset(0.0F, -8.0F, 2.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hollow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 14.0F, 4.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offset(4.0F, -2.5F, 0.0F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offset(-4.0F, -2.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(1.5F, 10.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(-1.5F, 10.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition veiled() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.5F, 10.0F, 14.0F, 7.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-6.0F, 0.0F, -4.5F, 12.0F, 14.0F, 9.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(112, 0).addBox(0.0F, 0.0F, -2.0F, 3.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.0F, 0.0F, -2.0F, 3.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition tiny() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.5F, -5.5F, -11.33F, 11.0F, 11.0F, 21.08F),
                PartPose.offset(0.0F, 14.0F, -2.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-6.0F, -6.0F, -10.2F, 12.0F, 6.05F, 10.2F)
                .texOffs(112, 0).addBox(-5.5F, 0.55F, -9.52F, 11.0F, 3.3F, 9.52F),
                PartPose.offset(0.0F, 14.0F, -13.33F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(154, 0).addBox(-2.75F, -2.75F, 0.0F, 5.5F, 5.5F, 10.2F)
                .texOffs(188, 0).addBox(-0.5F, -6.6F, 7.48F, 1.0F, 13.2F, 5.44F),
                PartPose.offset(0.0F, 14.0F, 7.86F));
        body.addOrReplaceChild("fin_t", CubeListBuilder.create()
                .texOffs(202, 0).addBox(-0.5F, -4.4F, 0.0F, 1.0F, 4.4F, 6.8F),
                PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.3491F, 0.0F, 0.0F));
        body.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(218, 0).addBox(0.0F, 0.0F, -2.0F, 7.7F, 1.0F, 5.1F),
                PartPose.offsetAndRotation(5.5F, 1.833F, 0.0F, 0.0F, 0.0F, 0.4363F));
        body.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-7.7F, 0.0F, -2.0F, 7.7F, 1.0F, 5.1F),
                PartPose.offsetAndRotation(-5.5F, 1.833F, 0.0F, 0.0F, 0.0F, -0.4363F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition theThing() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -8.0F, -13.33F, 14.0F, 16.0F, 24.8F),
                PartPose.offset(0.0F, 14.0F, -2.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-7.5F, -8.5F, -12.0F, 15.0F, 8.8F, 12.0F)
                .texOffs(132, 0).addBox(-7.0F, 0.8F, -11.2F, 14.0F, 4.8F, 11.2F),
                PartPose.offset(0.0F, 14.0F, -15.33F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(184, 0).addBox(-3.5F, -4.0F, 0.0F, 7.0F, 8.0F, 12.0F)
                .texOffs(222, 0).addBox(-0.5F, -9.6F, 8.8F, 1.0F, 19.2F, 6.4F),
                PartPose.offset(0.0F, 14.0F, 9.6F));
        body.addOrReplaceChild("fin_t", CubeListBuilder.create()
                .texOffs(238, 0).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 6.4F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
        body.addOrReplaceChild("fin_l", CubeListBuilder.create()
                .texOffs(0, 41).addBox(0.0F, 0.0F, -2.0F, 9.8F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(7.0F, 2.667F, 0.0F, 0.0F, 0.0F, 0.4363F));
        body.addOrReplaceChild("fin_r", CubeListBuilder.create()
                .texOffs(32, 41).addBox(-9.8F, 0.0F, -2.0F, 9.8F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(-7.0F, 2.667F, 0.0F, 0.0F, 0.0F, -0.4363F));
        head.addOrReplaceChild("lure", CubeListBuilder.create()
                .texOffs(64, 41).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 12.0F, 1.0F)
                .texOffs(68, 41).addBox(-1.5F, -15.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, -8.0F, -0.8727F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition trenchStalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 14.0F, 5.0F)
                .texOffs(26, 0).addBox(-0.5F, 0.0F, 2.5F, 1.0F, 14.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 1.047F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(30, 0).addBox(-4.0F, -5.0F, -7.0F, 8.0F, 5.0F, 8.0F)
                .texOffs(62, 0).addBox(-3.5F, 0.0F, -7.0F, 7.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, 8.0F, -1.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(90, 0).addBox(0.0F, 0.0F, -1.0F, 2.0F, 15.0F, 2.0F)
                .texOffs(98, 0).addBox(-0.5F, 14.0F, -2.0F, 3.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, 9.0F, 2.0F, -0.3491F, 0.0F, -0.3491F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 15.0F, 2.0F)
                .texOffs(0, 19).addBox(-2.5F, 14.0F, -2.0F, 3.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, 9.0F, 2.0F, -0.3491F, 0.0F, 0.3491F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(14, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(26, 19).addBox(-2.5F, 11.0F, -1.0F, 5.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 14.0F, 12.0F, 0.8727F, 0.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(38, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F)
                .texOffs(50, 19).addBox(-2.5F, 11.0F, -1.0F, 5.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 14.0F, 12.0F, 0.8727F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition seawalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 5.0F, 12.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 4.0F, -6.0F));
        body.addOrReplaceChild("house", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 10.0F, 14.0F)
                .texOffs(0, 24).addBox(-8.0F, -13.0F, -8.0F, 16.0F, 3.0F, 16.0F)
                .texOffs(64, 24).addBox(-5.0F, -16.0F, -5.0F, 10.0F, 3.0F, 10.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(104, 24).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 4.0F, -5.0F, 0.0F, 0.0F, -0.2443F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(116, 24).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 4.0F, -5.0F, 0.0F, 0.0F, 0.2443F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 4.0F, 5.0F, 0.0F, 0.0F, -0.2443F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(12, 47).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 4.0F, 5.0F, 0.0F, 0.0F, 0.2443F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition lurker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 11.0F, 12.0F)
                .texOffs(48, 0).addBox(-4.0F, -8.0F, -3.0F, 8.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 7.0F, 3.0F),
                PartPose.offset(0.0F, 13.0F, -6.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, 15.0F, -4.0F, 0.0F, 0.0F, -0.2793F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 15.0F, -4.0F, 0.0F, 0.0F, 0.2793F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(5.0F, 15.0F, 4.0F, 0.0F, 0.0F, -0.2793F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(12, 23).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-5.0F, 15.0F, 4.0F, 0.0F, 0.0F, 0.2793F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition brood() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -1.0F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 19.0F, -1.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(40, 0).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 19.0F, -0.5F, 0.0F, 0.0F, -0.4887F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 19.0F, -0.5F, 0.0F, 0.0F, 0.4887F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(68, 0).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 19.0F, 3.0F, 0.0F, 0.0F, -0.4887F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 19.0F, 3.0F, 0.0F, 0.0F, 0.4887F));
        body.addOrReplaceChild("leg_m0", CubeListBuilder.create()
                .texOffs(96, 0).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 0.0F, 1.5F, 0.0F, 0.0F, -0.4887F));
        body.addOrReplaceChild("leg_m1", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 0.0F, 1.5F, 0.0F, 0.0F, 0.4887F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition sanctumGuardian() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.0F, -11.0F, -4.0F, 2.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("hem", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        armR.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(32, 17).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 30.0F, 1.0F)
                .texOffs(36, 17).addBox(-1.5F, -24.0F, -0.5F, 3.0F, 6.0F, 1.0F),
                PartPose.offset(-1.5F, 11.0F, -1.0F));
        armL.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(44, 17).addBox(0.0F, -5.0F, -4.0F, 1.0F, 11.0F, 8.0F),
                PartPose.offset(2.5F, 7.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition prowler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 14.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -3.0F, -0.36F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(4.0F, -2.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F),
                PartPose.offset(-4.0F, -2.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(1.5F, 10.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                PartPose.offset(-1.5F, 10.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-5.0F, -7.5F, -5.0F, 10.0F, 1.0F, 10.0F)
                .texOffs(40, 18).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tails", CubeListBuilder.create()
                .texOffs(68, 18).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 9.0F, 5.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        armR.addOrReplaceChild("lamp", CubeListBuilder.create()
                .texOffs(96, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(-1.5F, 14.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hayruler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, 0.0F, -3.5F, 12.0F, 18.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.06981F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -11.0F, -0.24F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(70, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 18.0F, 4.0F),
                PartPose.offset(6.0F, -10.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 18.0F, 4.0F),
                PartPose.offset(-6.0F, -10.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F),
                PartPose.offset(2.0F, 6.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(118, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F),
                PartPose.offset(-2.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(134, 0).addBox(-1.5F, -1.0F, -5.0F, 3.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -4.0F, 0.3491F, 0.0F, 0.0F));
        head.addOrReplaceChild("straw", CubeListBuilder.create()
                .texOffs(150, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(190, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        armL.addOrReplaceChild("fin_gl", CubeListBuilder.create()
                .texOffs(214, 0).addBox(-2.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(218, 0).addBox(0.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(222, 0).addBox(1.5F, 0.0F, 0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(2.0F, 18.0F, 0.0F));
        armR.addOrReplaceChild("fin_gr", CubeListBuilder.create()
                .texOffs(226, 0).addBox(-2.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(230, 0).addBox(0.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(234, 0).addBox(1.5F, 0.0F, 0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(-2.0F, 18.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition commuter() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 12.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        armR.addOrReplaceChild("case", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 6.0F, 8.0F),
                PartPose.offset(-1.5F, 12.0F, 0.0F));
        head.addOrReplaceChild("brim", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-4.5F, -7.5F, -4.5F, 9.0F, 1.0F, 9.0F)
                .texOffs(56, 16).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition luckyCrane() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-0.5F, -6.0F, -1.0F, 1.0F, 7.0F, 2.0F)
                .texOffs(28, 0).addBox(-0.5F, -7.0F, -4.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, -3.0F, -0.6109F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 4.0F, 0.6109F, 0.0F, 0.0F));
        root.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -0.3F, -3.0F, 9.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(1.5F, 17.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        root.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-9.0F, -0.3F, -3.0F, 9.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(-1.5F, 17.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition dealer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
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
        head.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.4F, -8.4F, -4.4F, 8.8F, 4.0F, 8.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("bag", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 4.0F),
                PartPose.offset(0.0F, 3.0F, 2.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition partygoer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 15.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.06981F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-4.5F, -8.0F, -4.5F, 9.0F, 8.0F, 9.0F),
                PartPose.offset(0.0F, -6.0F, -0.24F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(62, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offset(4.0F, -5.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offset(-4.0F, -5.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offset(1.5F, 8.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F),
                PartPose.offset(-1.5F, 8.0F, 0.0F));
        head.addOrReplaceChild("hatp", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 2.0F, 6.0F)
                .texOffs(24, 23).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(40, 23).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
        armL.addOrReplaceChild("palm_l", CubeListBuilder.create()
                .texOffs(48, 23).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(68, 23).addBox(-2.0F, 2.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(72, 23).addBox(0.0F, 2.0F, -2.0F, 1.0F, 3.5F, 1.0F)
                .texOffs(76, 23).addBox(1.0F, 2.0F, 1.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(80, 23).addBox(-1.0F, 1.9F, -0.5F, 2.0F, 0.4F, 2.0F),
                PartPose.offset(1.5F, 18.0F, 0.0F));
        armR.addOrReplaceChild("palm_r", CubeListBuilder.create()
                .texOffs(88, 23).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(108, 23).addBox(1.0F, 2.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(112, 23).addBox(-1.0F, 2.0F, -2.0F, 1.0F, 3.5F, 1.0F)
                .texOffs(116, 23).addBox(-2.0F, 2.0F, 1.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(120, 23).addBox(-1.0F, 1.9F, -0.5F, 2.0F, 0.4F, 2.0F),
                PartPose.offset(-1.5F, 18.0F, 0.0F));
        body.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-5.0F, -1.0F, -4.0F, 10.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition kitty() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 17.0F, 3.0F),
                PartPose.offset(0.0F, -15.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, -15.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(42, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 25.0F, 2.0F),
                PartPose.offset(3.0F, -13.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 25.0F, 2.0F),
                PartPose.offset(-3.0F, -13.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offset(1.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offset(-1.0F, 2.0F, 0.0F));
        armL.addOrReplaceChild("fin_kl", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 6.0F, 1.0F)
                .texOffs(78, 0).addBox(0.4F, 0.0F, -1.0F, 1.0F, 7.0F, 1.0F)
                .texOffs(82, 0).addBox(0.0F, 0.0F, 0.6F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(1.0F, 23.0F, 0.0F));
        armR.addOrReplaceChild("fin_kr", CubeListBuilder.create()
                .texOffs(86, 0).addBox(0.0F, 0.0F, -1.0F, 1.0F, 6.0F, 1.0F)
                .texOffs(90, 0).addBox(-1.4F, 0.0F, -1.0F, 1.0F, 7.0F, 1.0F)
                .texOffs(94, 0).addBox(-1.0F, 0.0F, 0.6F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(-1.0F, 23.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition perfected() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("seg0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offset(0.0F, -3.0F, 0.0F));
        root.addOrReplaceChild("seg1", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, -1.53F, 0.0F, 0.0F, 0.0F, 0.5236F));
        root.addOrReplaceChild("seg2", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(9.53F, 2.5F, 0.0F, 0.0F, 0.0F, 1.047F));
        root.addOrReplaceChild("seg3", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(11.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        root.addOrReplaceChild("seg4", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(9.53F, 13.5F, 0.0F, 0.0F, 0.0F, 2.094F));
        root.addOrReplaceChild("seg5", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, 17.53F, 0.0F, 0.0F, 0.0F, 2.618F));
        root.addOrReplaceChild("seg6", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        root.addOrReplaceChild("seg7", CubeListBuilder.create()
                .texOffs(20, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, 17.53F, 0.0F, 0.0F, 0.0F, 3.665F));
        root.addOrReplaceChild("seg8", CubeListBuilder.create()
                .texOffs(40, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-9.53F, 13.5F, 0.0F, 0.0F, 0.0F, 4.189F));
        root.addOrReplaceChild("seg9", CubeListBuilder.create()
                .texOffs(60, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-11.0F, 8.0F, 0.0F, 0.0F, 0.0F, 4.712F));
        root.addOrReplaceChild("seg10", CubeListBuilder.create()
                .texOffs(80, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-9.53F, 2.5F, 0.0F, 0.0F, 0.0F, 5.236F));
        root.addOrReplaceChild("seg11", CubeListBuilder.create()
                .texOffs(100, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, -1.53F, 0.0F, 0.0F, 0.0F, 5.76F));
        root.addOrReplaceChild("orb", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        root.addOrReplaceChild("in0", CubeListBuilder.create()
                .texOffs(16, 12).addBox(-3.2F, -0.5F, -0.5F, 6.4F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 8.0F, -6.0F));
        root.addOrReplaceChild("in1", CubeListBuilder.create()
                .texOffs(32, 12).addBox(-3.2F, -0.5F, -0.5F, 6.4F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(5.2F, 8.0F, -3.0F, 0.0F, -1.047F, 0.0F));
        root.addOrReplaceChild("in2", CubeListBuilder.create()
                .texOffs(48, 12).addBox(-3.2F, -0.5F, -0.5F, 6.4F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(5.2F, 8.0F, 3.0F, 0.0F, -2.094F, 0.0F));
        root.addOrReplaceChild("in3", CubeListBuilder.create()
                .texOffs(64, 12).addBox(-3.2F, -0.5F, -0.5F, 6.4F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 6.0F, 0.0F, -3.142F, 0.0F));
        root.addOrReplaceChild("in4", CubeListBuilder.create()
                .texOffs(80, 12).addBox(-3.2F, -0.5F, -0.5F, 6.4F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-5.2F, 8.0F, 3.0F, 0.0F, -4.189F, 0.0F));
        root.addOrReplaceChild("in5", CubeListBuilder.create()
                .texOffs(96, 12).addBox(-3.2F, -0.5F, -0.5F, 6.4F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-5.2F, 8.0F, -3.0F, 0.0F, -5.236F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition pursuer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, 0.0F, -4.0F, 14.0F, 15.0F, 9.0F)
                .texOffs(46, 0).addBox(-10.0F, 3.0F, -2.0F, 20.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 8.0F),
                PartPose.offset(0.0F, 5.0F, -3.0F));
        body.addOrReplaceChild("head2", CubeListBuilder.create()
                .texOffs(36, 24).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 6.0F),
                PartPose.offsetAndRotation(-8.0F, 1.0F, -2.0F, 0.0F, 0.3491F, -0.4189F));
        body.addOrReplaceChild("head3", CubeListBuilder.create()
                .texOffs(62, 24).addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 6.0F),
                PartPose.offsetAndRotation(8.0F, 2.0F, -2.0F, 0.0F, -0.3491F, 0.384F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(88, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 17.0F, 3.0F),
                PartPose.offsetAndRotation(8.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(100, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 17.0F, 3.0F),
                PartPose.offsetAndRotation(-8.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
        body.addOrReplaceChild("grab0", CubeListBuilder.create()
                .texOffs(112, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 4.0F, -2.0F, -1.222F, 0.0F, -0.3491F));
        body.addOrReplaceChild("grab1", CubeListBuilder.create()
                .texOffs(120, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 6.0F, -2.0F, -1.222F, 0.0F, 0.5236F));
        body.addOrReplaceChild("grab2", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 8.0F, -2.0F, -1.222F, 0.0F, -0.6981F));
        body.addOrReplaceChild("grab3", CubeListBuilder.create()
                .texOffs(8, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 10.0F, -2.0F, -1.222F, 0.0F, 0.8727F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(16, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(4.0F, 18.0F, 1.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(32, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-4.0F, 18.0F, 1.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition bilgeCrawler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 9.0F)
                .texOffs(34, 0).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 1.0F, 7.0F),
                PartPose.offset(0.0F, 17.0F, -2.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-3.5F, -2.5F, -5.0F, 7.0F, 4.0F, 5.0F)
                .texOffs(84, 0).addBox(-4.0F, 1.0F, -7.0F, 2.0F, 1.5F, 6.0F)
                .texOffs(100, 0).addBox(2.0F, 1.0F, -7.0F, 2.0F, 1.5F, 6.0F),
                PartPose.offset(0.0F, 17.0F, -7.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-3.0F, -2.0F, 0.0F, 6.0F, 4.0F, 7.0F)
                .texOffs(26, 14).addBox(-2.0F, -1.5F, 7.0F, 4.0F, 3.0F, 6.0F)
                .texOffs(46, 14).addBox(-3.5F, -0.5F, 13.0F, 7.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 17.0F, 3.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(68, 14).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, 18.0F, -4.0F, 0.0F, 0.0F, -0.6632F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(86, 14).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 18.0F, -4.0F, 0.0F, 0.0F, 0.6632F));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(104, 14).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, 18.0F, 1.0F, 0.0F, 0.0F, -0.6632F));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 18.0F, 1.0F, 0.0F, 0.0F, 0.6632F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition lamplighter() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 16.0F, 4.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, -12.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(46, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 20.0F, 2.0F),
                PartPose.offset(3.5F, -10.5F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 20.0F, 2.0F),
                PartPose.offset(-3.5F, -10.5F, 0.0F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offset(1.5F, 4.0F, 0.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F),
                PartPose.offset(-1.5F, 4.0F, 0.0F));
        head.addOrReplaceChild("cap10", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 8.0F)
                .texOffs(0, 23).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(16, 23).addBox(-3.6F, 7.4F, -3.6F, 7.2F, 1.0F, 7.2F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(48, 23).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 10.0F, 5.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        armR.addOrReplaceChild("pole", CubeListBuilder.create()
                .texOffs(74, 23).addBox(-0.5F, -26.0F, -3.0F, 1.0F, 36.0F, 1.0F)
                .texOffs(78, 23).addBox(-1.5F, -29.0F, -4.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(-1.0F, 17.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition tarHand() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -2.5F, 6.0F, 14.0F, 5.0F)
                .texOffs(22, 0).addBox(-4.0F, -8.0F, -2.0F, 8.0F, 7.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.06981F));
        PartDefinition finT0 = body.addOrReplaceChild("fin_t0", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(-3.2F, -7.0F, 0.0F, -0.2793F, 0.0F, -0.2443F));
        PartDefinition finT1 = body.addOrReplaceChild("fin_t1", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, -7.0F, 0.0F, -0.2793F, 0.0F, -0.06981F));
        PartDefinition finT2 = body.addOrReplaceChild("fin_t2", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(1.2F, -7.0F, 0.0F, -0.2793F, 0.0F, 0.06981F));
        PartDefinition finT3 = body.addOrReplaceChild("fin_t3", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F),
                PartPose.offsetAndRotation(3.3F, -7.0F, 0.0F, -0.2793F, 0.0F, 0.2269F));
        finT0.addOrReplaceChild("tip0", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-0.9F, -5.0F, -0.9F, 1.8F, 5.0F, 1.8F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        finT1.addOrReplaceChild("tip1", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.9F, -5.0F, -0.9F, 1.8F, 5.0F, 1.8F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        finT2.addOrReplaceChild("tip2", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-0.9F, -5.0F, -0.9F, 1.8F, 5.0F, 1.8F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        finT3.addOrReplaceChild("tip3", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-0.9F, -5.0F, -0.9F, 1.8F, 5.0F, 1.8F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
        body.addOrReplaceChild("thumb", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -3.0F, 0.0F, -0.3491F, 0.0F, -0.9076F));
        root.addOrReplaceChild("pool", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 1.0F, 14.0F),
                PartPose.offset(0.0F, 23.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private CreatureShapes() {}
}
