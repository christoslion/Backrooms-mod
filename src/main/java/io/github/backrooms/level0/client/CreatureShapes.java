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
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F)
                .texOffs(24, 0).addBox(-5.0F, -0.5F, -1.5F, 10.0F, 3.0F, 3.0F)
                .texOffs(50, 0).addBox(-0.5F, 2.0F, 2.0F, 1.0F, 1.5F, 1.0F)
                .texOffs(54, 0).addBox(-0.5F, 5.0F, 2.0F, 1.0F, 1.5F, 1.0F)
                .texOffs(58, 0).addBox(-0.5F, 8.0F, 2.0F, 1.0F, 1.5F, 1.0F)
                .texOffs(62, 0).addBox(-0.5F, 11.0F, 2.0F, 1.0F, 1.5F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 2.0F, 0.2094F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-5.0F, -9.0F, -4.0F, 10.0F, 9.0F, 7.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 5.0F, 1.0F, 0.0F, 0.0F, -0.1745F));
        armL.addOrReplaceChild("arm_l2", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(116, 0).addBox(-1.0F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(120, 0).addBox(0.2F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(124, 0).addBox(-0.4F, 10.0F, 0.4F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.8727F, 0.0F, 0.4363F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 5.0F, 1.0F, 0.0F, 0.0F, 0.1745F));
        armR.addOrReplaceChild("arm_r2", CubeListBuilder.create()
                .texOffs(8, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F)
                .texOffs(16, 17).addBox(-1.0F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(20, 17).addBox(0.2F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(24, 17).addBox(-0.4F, 10.0F, 0.4F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.8727F, 0.0F, -0.4363F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(28, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(2.0F, 14.0F, 3.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(36, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(-2.0F, 14.0F, 3.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hound() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 6.0F, 14.0F)
                .texOffs(44, 0).addBox(-1.0F, -4.0F, -5.0F, 2.0F, 1.0F, 12.0F),
                PartPose.offset(0.0F, 11.0F, -1.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 6.0F)
                .texOffs(98, 0).addBox(-4.0F, -5.0F, -5.5F, 8.0F, 2.0F, 6.5F)
                .texOffs(0, 20).addBox(-4.0F, -4.0F, -5.0F, 1.0F, 9.0F, 5.5F)
                .texOffs(14, 20).addBox(3.0F, -4.0F, -5.0F, 1.0F, 9.0F, 5.5F)
                .texOffs(28, 20).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 10.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, -7.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(46, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offset(3.0F, 12.0F, -5.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(56, 20).addBox(-0.85F, -0.5F, -1.35F, 1.7F, 6.5F, 2.7F)
                .texOffs(66, 20).addBox(-1.5F, 5.0F, -4.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(78, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offset(-3.0F, 12.0F, -5.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(88, 20).addBox(-0.85F, -0.5F, -1.35F, 1.7F, 6.5F, 2.7F)
                .texOffs(98, 20).addBox(-1.5F, 5.0F, -4.0F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legBl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(110, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offset(3.0F, 12.0F, 6.0F));
        legBl.addOrReplaceChild("shin_bl", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-0.85F, -0.5F, -1.35F, 1.7F, 6.5F, 2.7F)
                .texOffs(10, 35).addBox(-1.5F, 5.0F, -2.6F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legBr = root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(22, 35).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F),
                PartPose.offset(-3.0F, 12.0F, 6.0F));
        legBr.addOrReplaceChild("shin_br", CubeListBuilder.create()
                .texOffs(32, 35).addBox(-0.85F, -0.5F, -1.35F, 1.7F, 6.5F, 2.7F)
                .texOffs(42, 35).addBox(-1.5F, 5.0F, -2.6F, 3.0F, 1.0F, 3.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(54, 35).addBox(-3.0F, 0.0F, -4.5F, 6.0F, 1.5F, 5.0F)
                .texOffs(76, 35).addBox(-2.6F, -1.0F, -4.4F, 0.7F, 1.0F, 0.7F)
                .texOffs(80, 35).addBox(-1.0F, -1.0F, -4.4F, 0.7F, 1.0F, 0.7F)
                .texOffs(84, 35).addBox(0.4F, -1.0F, -4.4F, 0.7F, 1.0F, 0.7F)
                .texOffs(88, 35).addBox(1.9F, -1.0F, -4.4F, 0.7F, 1.0F, 0.7F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -1.0F, 0.2094F, 0.0F, 0.0F));
        body.addOrReplaceChild("ribs", CubeListBuilder.create()
                .texOffs(92, 35).addBox(-4.3F, -1.5F, -4.0F, 8.6F, 3.5F, 1.0F)
                .texOffs(0, 45).addBox(-4.3F, -1.5F, -1.5F, 8.6F, 3.5F, 1.0F)
                .texOffs(20, 45).addBox(-4.3F, -1.5F, 1.0F, 8.6F, 3.5F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("hair_b", CubeListBuilder.create()
                .texOffs(40, 45).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -5.0F, 0.3142F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition clump() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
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
        body.addOrReplaceChild("eyes", CubeListBuilder.create()
                .texOffs(100, 42).addBox(3.0F, -6.2F, -6.6F, 2.0F, 2.0F, 1.0F)
                .texOffs(106, 42).addBox(-5.5F, -2.0F, -6.6F, 2.5F, 2.5F, 1.0F)
                .texOffs(114, 42).addBox(1.0F, 4.0F, -6.4F, 1.5F, 1.5F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("lump", CubeListBuilder.create()
                .texOffs(0, 57).addBox(4.0F, -2.0F, 0.0F, 4.0F, 6.0F, 5.0F)
                .texOffs(18, 57).addBox(-8.0F, 0.0F, -2.0F, 4.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition deathmoth() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 8.0F)
                .texOffs(22, 0).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 20.0F, 0.0F));
        PartDefinition wingL = root.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 11).addBox(0.0F, 0.0F, -4.0F, 9.0F, 0.5F, 8.0F),
                PartPose.offset(1.0F, 19.0F, -1.0F));
        PartDefinition wingR = root.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-9.0F, 0.0F, -4.0F, 9.0F, 0.5F, 8.0F),
                PartPose.offset(-1.0F, 19.0F, -1.0F));
        root.addOrReplaceChild("antenna_l", CubeListBuilder.create()
                .texOffs(34, 20).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 0.5F, 4.0F)
                .texOffs(44, 20).addBox(-1.3F, 0.0F, -3.5F, 2.6F, 0.4F, 0.8F)
                .texOffs(52, 20).addBox(-1.1F, 0.0F, -2.0F, 2.2F, 0.4F, 0.8F),
                PartPose.offsetAndRotation(1.0F, 18.0F, -5.0F, -0.5236F, -0.3491F, 0.0F));
        root.addOrReplaceChild("antenna_r", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 0.5F, 4.0F)
                .texOffs(10, 29).addBox(-1.3F, 0.0F, -3.5F, 2.6F, 0.4F, 0.8F)
                .texOffs(18, 29).addBox(-1.1F, 0.0F, -2.0F, 2.2F, 0.4F, 0.8F),
                PartPose.offsetAndRotation(-1.0F, 18.0F, -5.0F, -0.5236F, 0.3491F, 0.0F));
        root.addOrReplaceChild("legs", CubeListBuilder.create()
                .texOffs(26, 29).addBox(-2.0F, 0.0F, -2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(30, 29).addBox(1.0F, 0.0F, -2.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(34, 29).addBox(-2.0F, 0.0F, 1.0F, 1.0F, 2.0F, 1.0F)
                .texOffs(38, 29).addBox(1.0F, 0.0F, 1.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 21.5F, 0.0F));
        body.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(42, 29).addBox(-2.2F, -2.0F, -3.4F, 4.4F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        wingL.addOrReplaceChild("hind_l", CubeListBuilder.create()
                .texOffs(0, 35).addBox(0.0F, 0.0F, 0.0F, 7.0F, 0.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.2F, 3.0F, 0.0F, -0.384F, 0.0F));
        wingR.addOrReplaceChild("hind_r", CubeListBuilder.create()
                .texOffs(26, 35).addBox(-7.0F, 0.0F, 0.0F, 7.0F, 0.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.2F, 3.0F, 0.0F, 0.384F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition skinStealer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(4.0F, -0.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(76, 0).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(92, 0).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-4.0F, -0.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(0, 17).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 17).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F),
                PartPose.offset(2.0F, 11.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 17).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 17).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F),
                PartPose.offset(-2.0F, 11.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 17).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 17).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        head.addOrReplaceChild("features", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-0.5F, -4.5F, -4.3F, 1.0F, 1.8F, 1.0F)
                .texOffs(4, 28).addBox(-4.1F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F)
                .texOffs(10, 28).addBox(3.4F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(16, 28).addBox(-3.8F, -0.6F, -2.9F, 7.6F, 1.4F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("mop", CubeListBuilder.create()
                .texOffs(44, 28).addBox(-3.8F, -8.5F, -3.8F, 7.6F, 2.0F, 7.6F)
                .texOffs(76, 28).addBox(-3.8F, -6.6F, 1.0F, 7.6F, 4.0F, 2.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("flap", CubeListBuilder.create()
                .texOffs(98, 28).addBox(-4.3F, -1.0F, -2.4F, 8.6F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition wretch() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 11.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.3142F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, 3.0F, -1.08F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(4.0F, 3.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(76, 0).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(92, 0).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-4.0F, 3.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(0, 15).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 15).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 15).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 15).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(52, 15).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 15).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 15).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(106, 15).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("features", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-0.5F, -4.5F, -4.3F, 1.0F, 1.8F, 1.0F)
                .texOffs(4, 25).addBox(-4.1F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F)
                .texOffs(10, 25).addBox(3.4F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(16, 25).addBox(-0.6F, 1.0F, 0.0F, 1.2F, 1.5F, 1.0F)
                .texOffs(22, 25).addBox(-0.6F, 3.5F, 0.0F, 1.2F, 1.5F, 1.0F)
                .texOffs(28, 25).addBox(-0.6F, 6.0F, 0.0F, 1.2F, 1.5F, 1.0F)
                .texOffs(34, 25).addBox(-0.6F, 8.5F, 0.0F, 1.2F, 1.5F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 2.0F));
        body.addOrReplaceChild("strips", CubeListBuilder.create()
                .texOffs(40, 25).addBox(-3.8F, -0.5F, -2.3F, 2.0F, 4.0F, 0.6F)
                .texOffs(46, 25).addBox(0.5F, -0.5F, -2.4F, 2.4F, 3.0F, 0.6F)
                .texOffs(54, 25).addBox(-2.0F, -0.5F, 1.9F, 3.0F, 5.0F, 0.6F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        head.addOrReplaceChild("tuft", CubeListBuilder.create()
                .texOffs(62, 25).addBox(-3.2F, -8.8F, -1.0F, 2.0F, 5.0F, 4.0F)
                .texOffs(74, 25).addBox(1.0F, -8.6F, -3.0F, 2.6F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition duller() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0.0F, -1.5F, 7.0F, 15.0F, 3.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, -9.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(44, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offset(3.5F, -7.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 11.5F, 1.7F)
                .texOffs(60, 0).addBox(-1.1F, 11.0F, -1.1F, 2.2F, 2.0F, 2.2F)
                .texOffs(72, 0).addBox(-1.0F, 13.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(76, 0).addBox(0.2F, 13.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(80, 0).addBox(-0.4F, 13.0F, 0.2F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(1.0F, 12.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offset(-3.5F, -7.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 11.5F, 1.7F)
                .texOffs(100, 0).addBox(-1.1F, 11.0F, -1.1F, 2.2F, 2.0F, 2.2F)
                .texOffs(112, 0).addBox(-1.0F, 13.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(116, 0).addBox(0.2F, 13.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(120, 0).addBox(-0.4F, 13.0F, 0.2F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(-1.0F, 12.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offset(1.0F, 6.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(8, 18).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 9.5F, 1.7F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(16, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offset(-1.0F, 6.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(24, 18).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 9.5F, 1.7F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        body.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(32, 18).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("hips", CubeListBuilder.create()
                .texOffs(40, 18).addBox(-3.0F, -1.5F, -1.3F, 6.0F, 2.0F, 2.6F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition theDrowned() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 12.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 2.0F, -0.36F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(5.0F, 2.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(96, 0).addBox(-2.1F, 4.5F, -2.1F, 4.2F, 2.5F, 4.2F)
                .texOffs(116, 0).addBox(-0.5F, 4.5F, -3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-5.0F, 2.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(16, 18).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(32, 18).addBox(-2.1F, 4.5F, -2.1F, 4.2F, 2.5F, 4.2F)
                .texOffs(52, 18).addBox(-0.5F, 4.5F, -3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(56, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(72, 18).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(88, 18).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(110, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(16, 28).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("weeds", CubeListBuilder.create()
                .texOffs(38, 28).addBox(-4.4F, -8.4F, -4.4F, 8.8F, 1.5F, 8.8F)
                .texOffs(74, 28).addBox(-4.6F, -7.0F, -2.0F, 1.0F, 9.0F, 2.0F)
                .texOffs(80, 28).addBox(3.7F, -7.0F, -3.0F, 1.0F, 7.0F, 2.0F)
                .texOffs(86, 28).addBox(-2.0F, -7.0F, 3.7F, 4.0F, 10.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("weeds_b", CubeListBuilder.create()
                .texOffs(96, 28).addBox(-5.4F, -0.4F, -3.4F, 4.0F, 1.4F, 6.8F)
                .texOffs(118, 28).addBox(2.0F, 0.0F, -3.4F, 1.5F, 8.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("hem", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-5.3F, -1.5F, -3.3F, 10.6F, 5.0F, 6.6F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition automaton() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 10.0F, 6.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(5.0F, 5.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 4.5F, 3.7F)
                .texOffs(96, 0).addBox(-2.1F, 3.5F, -2.1F, 4.2F, 2.5F, 4.2F)
                .texOffs(116, 0).addBox(-0.5F, 3.5F, -3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-5.0F, 5.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 4.5F, 3.7F)
                .texOffs(32, 16).addBox(-2.1F, 3.5F, -2.1F, 4.2F, 2.5F, 4.2F)
                .texOffs(52, 16).addBox(-0.5F, 3.5F, -3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(2.0F, 14.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(88, 16).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(110, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(-2.0F, 14.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(16, 26).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 5.0F, 0.0F));
        head.addOrReplaceChild("antenna", CubeListBuilder.create()
                .texOffs(38, 26).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        head.addOrReplaceChild("bolts", CubeListBuilder.create()
                .texOffs(42, 26).addBox(-5.0F, -5.5F, -1.0F, 1.2F, 2.5F, 2.5F)
                .texOffs(52, 26).addBox(3.8F, -5.5F, -1.0F, 1.2F, 2.5F, 2.5F)
                .texOffs(62, 26).addBox(-3.0F, -2.2F, -4.6F, 6.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(76, 26).addBox(-3.5F, 1.5F, -3.8F, 4.0F, 4.0F, 1.0F)
                .texOffs(86, 26).addBox(1.5F, 2.0F, -3.6F, 2.0F, 2.0F, 0.8F)
                .texOffs(92, 26).addBox(-5.4F, 9.0F, -3.4F, 10.8F, 1.5F, 6.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tank", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-3.0F, 0.0F, 0.0F, 2.6F, 7.0F, 2.6F)
                .texOffs(12, 36).addBox(0.4F, 0.0F, 0.0F, 2.6F, 7.0F, 2.6F),
                PartPose.offset(0.0F, 1.0F, 3.0F));
        armL.addOrReplaceChild("pad_al", CubeListBuilder.create()
                .texOffs(24, 36).addBox(-0.3F, -2.2F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("pad_ar", CubeListBuilder.create()
                .texOffs(44, 36).addBox(-4.7F, -2.2F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(48, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offset(3.5F, -2.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 9.5F, 1.7F)
                .texOffs(64, 0).addBox(-1.1F, 9.0F, -1.1F, 2.2F, 2.0F, 2.2F)
                .texOffs(76, 0).addBox(-1.0F, 11.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(80, 0).addBox(0.2F, 11.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(84, 0).addBox(-0.4F, 11.0F, 0.2F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(1.0F, 9.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offset(-3.5F, -2.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 9.5F, 1.7F)
                .texOffs(104, 0).addBox(-1.1F, 9.0F, -1.1F, 2.2F, 2.0F, 2.2F)
                .texOffs(116, 0).addBox(-1.0F, 11.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(120, 0).addBox(0.2F, 11.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(124, 0).addBox(-0.4F, 11.0F, 0.2F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(-1.0F, 9.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(1.5F, 9.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(12, 16).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(24, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-1.5F, 9.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition survivor() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(80, 0).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(96, 0).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(0, 16).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 16).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition pack = body.addOrReplaceChild("pack", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 9.0F, 4.0F),
                PartPose.offset(0.0F, 1.0F, 2.0F));
        head.addOrReplaceChild("features", CubeListBuilder.create()
                .texOffs(22, 27).addBox(-0.5F, -4.5F, -4.8F, 1.0F, 1.8F, 1.0F)
                .texOffs(26, 27).addBox(-4.6F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F)
                .texOffs(32, 27).addBox(3.9F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(38, 27).addBox(-4.3F, -0.6F, -3.4F, 8.6F, 1.4F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("mop", CubeListBuilder.create()
                .texOffs(70, 27).addBox(-4.3F, -8.5F, -4.3F, 8.6F, 2.2F, 8.6F)
                .texOffs(0, 40).addBox(-4.3F, -6.4F, 1.0F, 8.6F, 4.4F, 3.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("straps", CubeListBuilder.create()
                .texOffs(26, 40).addBox(-3.2F, -0.2F, -2.4F, 1.4F, 9.0F, 0.6F)
                .texOffs(32, 40).addBox(1.8F, -0.2F, -2.4F, 1.4F, 9.0F, 0.6F)
                .texOffs(38, 40).addBox(-4.2F, 10.0F, -2.3F, 8.4F, 1.4F, 4.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        pack.addOrReplaceChild("roll", CubeListBuilder.create()
                .texOffs(66, 40).addBox(-4.0F, -2.4F, 0.6F, 8.0F, 2.6F, 2.6F)
                .texOffs(88, 40).addBox(-2.5F, 4.0F, 3.6F, 5.0F, 4.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition guard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0.0F, -2.0F, 9.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(4.5F, 1.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 4.5F, 3.7F)
                .texOffs(90, 0).addBox(-2.1F, 3.5F, -2.1F, 4.2F, 2.5F, 4.2F)
                .texOffs(110, 0).addBox(-0.5F, 3.5F, -3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-4.5F, 1.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 4.5F, 3.7F)
                .texOffs(32, 16).addBox(-2.1F, 3.5F, -2.1F, 4.2F, 2.5F, 4.2F)
                .texOffs(52, 16).addBox(-0.5F, 3.5F, -3.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(72, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(88, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(110, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(16, 27).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("helmet", CubeListBuilder.create()
                .texOffs(38, 27).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 4.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        foreR.addOrReplaceChild("gun", CubeListBuilder.create()
                .texOffs(74, 27).addBox(-1.0F, -1.0F, -10.0F, 2.0F, 2.0F, 13.0F)
                .texOffs(104, 27).addBox(-0.5F, 1.0F, -3.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 4.5F, 0.0F));
        head.addOrReplaceChild("features", CubeListBuilder.create()
                .texOffs(110, 27).addBox(-0.5F, -4.5F, -4.8F, 1.0F, 1.8F, 1.0F)
                .texOffs(114, 27).addBox(-4.6F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F)
                .texOffs(120, 27).addBox(3.9F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("kit", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-4.0F, 4.0F, -3.2F, 2.4F, 3.0F, 1.4F)
                .texOffs(10, 42).addBox(-1.2F, 4.0F, -3.2F, 2.4F, 3.0F, 1.4F)
                .texOffs(20, 42).addBox(1.6F, 4.0F, -3.2F, 2.4F, 3.0F, 1.4F)
                .texOffs(30, 42).addBox(-4.7F, 10.0F, -2.4F, 9.4F, 1.6F, 4.8F)
                .texOffs(60, 42).addBox(2.4F, 0.5F, -2.9F, 1.4F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("brim", CubeListBuilder.create()
                .texOffs(66, 42).addBox(-4.7F, -5.4F, -5.6F, 9.4F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armL.addOrReplaceChild("pad_al", CubeListBuilder.create()
                .texOffs(90, 42).addBox(-0.3F, -2.0F, -2.4F, 4.8F, 3.0F, 4.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("pad_ar", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-4.5F, -2.0F, -2.4F, 4.8F, 3.0F, 4.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition bellhop() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F),
                PartPose.offset(0.0F, -1.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -1.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(4.0F, 0.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(76, 0).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(92, 0).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 5.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(-4.0F, 0.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(0, 17).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 17).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 5.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 17).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 17).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 17).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 17).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition cap = head.addOrReplaceChild("cap", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-3.0F, -11.0F, -3.0F, 6.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        foreR.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(24, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 6.5F, 0.0F));
        armL.addOrReplaceChild("epau_l", CubeListBuilder.create()
                .texOffs(36, 28).addBox(-0.3F, -2.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("epau_r", CubeListBuilder.create()
                .texOffs(52, 28).addBox(-3.7F, -2.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tailsb", CubeListBuilder.create()
                .texOffs(68, 28).addBox(-4.2F, -0.5F, -2.3F, 8.4F, 4.0F, 4.6F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(96, 28).addBox(-3.6F, -0.7F, -2.6F, 7.2F, 1.6F, 5.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        cap.addOrReplaceChild("button", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-0.7F, -0.8F, -0.7F, 1.4F, 1.0F, 1.4F),
                PartPose.offset(0.0F, -11.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition croupier() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 0.0F, -2.0F, 9.0F, 13.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(4.5F, 1.5F, 0.0F));
        PartDefinition foreL = armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(70, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(82, 0).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(98, 0).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 5.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(-4.5F, 1.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(0, 17).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 17).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 5.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 17).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(52, 17).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 17).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 5.5F, 3.7F)
                .texOffs(106, 17).addBox(-2.2F, 3.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        foreL.addOrReplaceChild("dice", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 6.5F, 0.0F));
        body.addOrReplaceChild("tie", CubeListBuilder.create()
                .texOffs(16, 27).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, -2.0F));
        head.addOrReplaceChild("visor", CubeListBuilder.create()
                .texOffs(26, 27).addBox(-4.3F, -8.0F, -4.3F, 8.6F, 1.2F, 8.6F)
                .texOffs(62, 27).addBox(-4.0F, -7.5F, -6.6F, 8.0F, 0.5F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cuffs", CubeListBuilder.create()
                .texOffs(84, 27).addBox(-4.7F, 11.0F, -2.3F, 9.4F, 1.5F, 4.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition faceling() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(80, 0).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(96, 0).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(0, 16).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 16).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("features", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-4.6F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F)
                .texOffs(6, 27).addBox(3.9F, -5.0F, -0.5F, 0.7F, 1.8F, 1.3F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(12, 27).addBox(-4.3F, -0.6F, -3.4F, 8.6F, 1.4F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("mop", CubeListBuilder.create()
                .texOffs(44, 27).addBox(-4.3F, -8.5F, -4.3F, 8.6F, 2.0F, 8.6F)
                .texOffs(80, 27).addBox(-4.3F, -6.6F, 1.4F, 8.6F, 4.6F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("belt", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-4.2F, 10.8F, -2.2F, 8.4F, 1.3F, 4.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition archivist() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 16.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 17.0F, 8.0F),
                PartPose.offset(0.0F, 7.0F, 1.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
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
        PartDefinition tome = body.addOrReplaceChild("tome", CubeListBuilder.create()
                .texOffs(48, 25).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 6.0F, 3.0F),
                PartPose.offset(0.0F, 9.0F, -3.0F));
        head.addOrReplaceChild("peak", CubeListBuilder.create()
                .texOffs(70, 25).addBox(-3.0F, -2.5F, -2.0F, 6.0F, 3.5F, 6.0F)
                .texOffs(94, 25).addBox(-1.5F, -3.5F, 2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
        body.addOrReplaceChild("belt", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-5.4F, -0.5F, -3.4F, 10.8F, 1.6F, 6.8F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        skirt.addOrReplaceChild("scrolls", CubeListBuilder.create()
                .texOffs(36, 47).addBox(4.5F, 1.0F, -4.8F, 1.8F, 6.0F, 1.8F)
                .texOffs(44, 47).addBox(-6.2F, 1.5F, -4.8F, 1.8F, 5.0F, 1.8F)
                .texOffs(52, 47).addBox(-1.0F, 1.0F, -4.6F, 1.0F, 11.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        tome.addOrReplaceChild("pages", CubeListBuilder.create()
                .texOffs(56, 47).addBox(-3.6F, 0.4F, -3.4F, 7.2F, 5.2F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("pauld", CubeListBuilder.create()
                .texOffs(74, 47).addBox(-6.0F, -1.0F, -3.6F, 12.0F, 4.0F, 7.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition argosSentinel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, 0.0F, -3.5F, 12.0F, 15.0F, 7.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(70, 0).addBox(0.0F, -1.5F, -2.5F, 5.0F, 8.0F, 5.0F),
                PartPose.offset(6.0F, -2.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2.35F, -0.5F, -2.35F, 4.7F, 6.5F, 4.7F)
                .texOffs(0, 22).addBox(-2.6F, 5.5F, -2.6F, 5.2F, 2.5F, 5.2F)
                .texOffs(24, 22).addBox(-0.5F, 5.5F, -3.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(28, 22).addBox(-5.0F, -1.5F, -2.5F, 5.0F, 8.0F, 5.0F),
                PartPose.offset(-6.0F, -2.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(48, 22).addBox(-2.35F, -0.5F, -2.35F, 4.7F, 6.5F, 4.7F)
                .texOffs(68, 22).addBox(-2.6F, 5.5F, -2.6F, 5.2F, 2.5F, 5.2F)
                .texOffs(92, 22).addBox(-0.5F, 5.5F, -3.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(96, 22).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F),
                PartPose.offset(2.5F, 11.0F, 0.0F));
        PartDefinition shinL = legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-2.35F, -0.5F, -2.35F, 4.7F, 6.5F, 4.7F)
                .texOffs(20, 35).addBox(-2.7F, 4.0F, -4.1F, 5.4F, 2.0F, 6.8F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(46, 35).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F),
                PartPose.offset(-2.5F, 11.0F, 0.0F));
        PartDefinition shinR = legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(66, 35).addBox(-2.35F, -0.5F, -2.35F, 4.7F, 6.5F, 4.7F)
                .texOffs(86, 35).addBox(-2.7F, 4.0F, -4.1F, 5.4F, 2.0F, 6.8F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition crest = head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-0.5F, -4.0F, -4.0F, 1.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        foreR.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(18, 47).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(26, 47).addBox(-3.0F, -5.0F, -1.5F, 6.0F, 1.0F, 3.0F)
                .texOffs(44, 47).addBox(-1.0F, -27.0F, -0.5F, 2.0F, 22.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, 0.3491F, 0.0F, 0.0F));
        armL.addOrReplaceChild("pad_l", CubeListBuilder.create()
                .texOffs(50, 47).addBox(-0.5F, -3.0F, -3.5F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("pad_r", CubeListBuilder.create()
                .texOffs(76, 47).addBox(-5.5F, -3.0F, -3.5F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        crest.addOrReplaceChild("plume", CubeListBuilder.create()
                .texOffs(102, 47).addBox(-0.8F, -6.0F, 0.0F, 1.6F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-5.5F, 0.0F, 0.0F, 11.0F, 25.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.6F, 0.1222F, 0.0F, 0.0F));
        body.addOrReplaceChild("skirtp", CubeListBuilder.create()
                .texOffs(24, 70).addBox(-6.3F, -1.5F, -3.8F, 12.6F, 2.0F, 7.6F)
                .texOffs(66, 70).addBox(-2.5F, 0.0F, -4.0F, 5.0F, 7.0F, 0.8F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        shinL.addOrReplaceChild("kn_l", CubeListBuilder.create()
                .texOffs(78, 70).addBox(-2.8F, -1.5F, -3.4F, 5.6F, 3.0F, 1.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        shinR.addOrReplaceChild("kn_r", CubeListBuilder.create()
                .texOffs(94, 70).addBox(-2.8F, -1.5F, -3.4F, 5.6F, 3.0F, 1.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition mimicry() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 15.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F),
                PartPose.offset(0.0F, -5.0F, -0.84F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(50, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(3.5F, -4.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 8.5F, 1.7F)
                .texOffs(66, 0).addBox(-1.1F, 8.0F, -1.1F, 2.2F, 2.0F, 2.2F)
                .texOffs(78, 0).addBox(-1.0F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(82, 0).addBox(0.2F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(86, 0).addBox(-0.4F, 10.0F, 0.2F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(1.0F, 8.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(-3.5F, -4.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 8.5F, 1.7F)
                .texOffs(106, 0).addBox(-1.1F, 8.0F, -1.1F, 2.2F, 2.0F, 2.2F)
                .texOffs(118, 0).addBox(-1.0F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(122, 0).addBox(0.2F, 10.0F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(0, 19).addBox(-0.4F, 10.0F, 0.2F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(-1.0F, 8.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(4, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(1.5F, 9.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(16, 19).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(28, 19).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-1.5F, 9.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(40, 19).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        head.addOrReplaceChild("throat", CubeListBuilder.create()
                .texOffs(52, 19).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -2.0F));
        head.addOrReplaceChild("maw", CubeListBuilder.create()
                .texOffs(66, 19).addBox(-3.0F, 0.0F, -2.5F, 6.0F, 4.0F, 4.0F)
                .texOffs(86, 19).addBox(-2.6F, -1.0F, -2.4F, 0.7F, 1.4F, 0.7F)
                .texOffs(90, 19).addBox(-1.0F, -1.0F, -2.4F, 0.7F, 1.4F, 0.7F)
                .texOffs(94, 19).addBox(0.5F, -1.0F, -2.4F, 0.7F, 1.4F, 0.7F)
                .texOffs(98, 19).addBox(1.9F, -1.0F, -2.4F, 0.7F, 1.4F, 0.7F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -2.0F, 0.4538F, 0.0F, 0.0F));
        body.addOrReplaceChild("ribs", CubeListBuilder.create()
                .texOffs(102, 19).addBox(-3.8F, 2.0F, -2.4F, 7.6F, 1.2F, 4.8F)
                .texOffs(0, 30).addBox(-3.8F, 5.0F, -2.4F, 7.6F, 1.2F, 4.8F)
                .texOffs(26, 30).addBox(-3.8F, 8.0F, -2.4F, 7.6F, 1.2F, 4.8F)
                .texOffs(52, 30).addBox(-3.8F, 11.0F, -2.4F, 7.6F, 1.2F, 4.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(42, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(3.0F, 1.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 5.5F, 1.7F)
                .texOffs(58, 0).addBox(-1.1F, 4.5F, -1.1F, 2.2F, 2.5F, 2.2F)
                .texOffs(70, 0).addBox(-0.5F, 4.5F, -2.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(-3.0F, 1.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(82, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 5.5F, 1.7F)
                .texOffs(90, 0).addBox(-1.1F, 4.5F, -1.1F, 2.2F, 2.5F, 2.2F)
                .texOffs(102, 0).addBox(-0.5F, 4.5F, -2.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(1.5F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 6.5F, 2.7F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(12, 15).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-1.5F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(24, 15).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 6.5F, 2.7F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition gown = body.addOrReplaceChild("gown", CubeListBuilder.create()
                .texOffs(36, 15).addBox(-4.5F, 0.0F, -3.5F, 9.0F, 10.0F, 7.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        head.addOrReplaceChild("hairb", CubeListBuilder.create()
                .texOffs(68, 15).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 14.0F, 2.0F),
                PartPose.offset(0.0F, -8.0F, 2.0F));
        head.addOrReplaceChild("bangs", CubeListBuilder.create()
                .texOffs(86, 15).addBox(-3.3F, -8.5F, -3.4F, 6.6F, 1.6F, 6.8F)
                .texOffs(114, 15).addBox(-3.5F, -7.0F, -3.3F, 1.2F, 10.0F, 2.5F)
                .texOffs(0, 32).addBox(2.3F, -7.0F, -3.3F, 1.2F, 10.0F, 2.5F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("bow", CubeListBuilder.create()
                .texOffs(10, 32).addBox(-3.5F, -2.0F, 0.0F, 3.0F, 3.0F, 1.0F)
                .texOffs(18, 32).addBox(0.5F, -2.0F, 0.0F, 3.0F, 3.0F, 1.0F)
                .texOffs(26, 32).addBox(-0.6F, -1.0F, 0.1F, 1.2F, 7.0F, 0.8F),
                PartPose.offset(0.0F, 12.0F, 1.6F));
        gown.addOrReplaceChild("flare", CubeListBuilder.create()
                .texOffs(32, 32).addBox(-5.3F, 0.0F, -4.3F, 10.6F, 3.0F, 8.6F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hollow() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 14.0F, 4.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(4.0F, -2.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 6.5F, 2.7F)
                .texOffs(80, 0).addBox(-1.6F, 6.0F, -1.6F, 3.2F, 2.0F, 3.2F)
                .texOffs(96, 0).addBox(-1.5F, 8.0F, -1.5F, 0.8F, 4.0F, 0.8F)
                .texOffs(100, 0).addBox(0.7F, 8.0F, -1.5F, 0.8F, 4.0F, 0.8F)
                .texOffs(104, 0).addBox(-0.4F, 8.0F, 0.7F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-4.0F, -2.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 6.5F, 2.7F)
                .texOffs(12, 18).addBox(-1.6F, 6.0F, -1.6F, 3.2F, 2.0F, 3.2F)
                .texOffs(28, 18).addBox(-1.5F, 8.0F, -1.5F, 0.8F, 4.0F, 0.8F)
                .texOffs(32, 18).addBox(0.7F, 8.0F, -1.5F, 0.8F, 4.0F, 0.8F)
                .texOffs(36, 18).addBox(-0.4F, 8.0F, 0.7F, 0.8F, 4.0F, 0.8F),
                PartPose.offsetAndRotation(-1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(40, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(1.5F, 10.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(52, 18).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(64, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(-1.5F, 10.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(76, 18).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        body.addOrReplaceChild("shreds", CubeListBuilder.create()
                .texOffs(88, 18).addBox(-4.0F, -1.0F, -2.2F, 1.6F, 7.0F, 0.6F)
                .texOffs(94, 18).addBox(-1.0F, -1.0F, -2.3F, 1.6F, 5.0F, 0.6F)
                .texOffs(100, 18).addBox(2.3F, -1.0F, -2.2F, 1.6F, 8.0F, 0.6F)
                .texOffs(106, 18).addBox(-3.0F, -1.0F, 1.7F, 1.6F, 9.0F, 0.6F)
                .texOffs(112, 18).addBox(1.0F, -1.0F, 1.8F, 1.6F, 6.0F, 0.6F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        body.addOrReplaceChild("mantle", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-5.0F, -0.6F, -2.6F, 10.0F, 4.0F, 5.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition veiled() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, 0.0F, -3.5F, 10.0F, 14.0F, 7.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-6.0F, 0.0F, -4.5F, 12.0F, 14.0F, 9.0F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F),
                PartPose.offset(0.0F, -4.0F, 0.0F));
        root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(112, 0).addBox(0.0F, 0.0F, -2.0F, 3.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-3.0F, 0.0F, -2.0F, 3.0F, 13.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
        skirt.addOrReplaceChild("corners", CubeListBuilder.create()
                .texOffs(14, 23).addBox(-6.8F, -3.0F, -5.2F, 3.4F, 3.0F, 3.4F)
                .texOffs(30, 23).addBox(3.4F, -3.0F, -5.2F, 3.4F, 3.0F, 3.4F)
                .texOffs(46, 23).addBox(-6.8F, -3.0F, 1.8F, 3.4F, 3.0F, 3.4F)
                .texOffs(62, 23).addBox(3.4F, -3.0F, 1.8F, 3.4F, 3.0F, 3.4F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        head.addOrReplaceChild("fold", CubeListBuilder.create()
                .texOffs(78, 23).addBox(-3.0F, -9.6F, -3.0F, 6.0F, 1.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("drape", CubeListBuilder.create()
                .texOffs(102, 23).addBox(-5.6F, 2.0F, -4.0F, 2.5F, 13.0F, 8.0F)
                .texOffs(0, 44).addBox(3.1F, 2.0F, -4.0F, 2.5F, 13.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition tiny() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.5F, -5.5F, -11.33F, 11.0F, 11.0F, 21.08F),
                PartPose.offset(0.0F, 14.0F, -2.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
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
        body.addOrReplaceChild("spines", CubeListBuilder.create()
                .texOffs(28, 33).addBox(-0.5F, -3.0F, -7.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(34, 33).addBox(-0.5F, -4.0F, -3.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(40, 33).addBox(-0.5F, -3.0F, 1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(46, 33).addBox(-0.5F, -4.0F, 5.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(52, 33).addBox(-0.5F, -3.0F, 9.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.4189F, 0.0F, 0.0F));
        body.addOrReplaceChild("gills", CubeListBuilder.create()
                .texOffs(58, 33).addBox(5.5F, -2.0F, -9.0F, 0.6F, 5.0F, 0.8F)
                .texOffs(62, 33).addBox(5.5F, -2.0F, -7.2F, 0.6F, 5.0F, 0.8F)
                .texOffs(66, 33).addBox(5.5F, -2.0F, -5.4F, 0.6F, 5.0F, 0.8F)
                .texOffs(70, 33).addBox(-6.1F, -2.0F, -9.0F, 0.6F, 5.0F, 0.8F)
                .texOffs(74, 33).addBox(-6.1F, -2.0F, -7.2F, 0.6F, 5.0F, 0.8F)
                .texOffs(78, 33).addBox(-6.1F, -2.0F, -5.4F, 0.6F, 5.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("teeth", CubeListBuilder.create()
                .texOffs(82, 33).addBox(-5.1F, 0.0F, -9.5F, 0.9F, 1.8F, 0.9F)
                .texOffs(86, 33).addBox(4.2F, 0.0F, -9.5F, 0.9F, 1.8F, 0.9F)
                .texOffs(90, 33).addBox(-5.1F, 0.0F, -7.0F, 0.9F, 1.8F, 0.9F)
                .texOffs(94, 33).addBox(4.2F, 0.0F, -7.0F, 0.9F, 1.8F, 0.9F)
                .texOffs(98, 33).addBox(-4.0F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(102, 33).addBox(-2.0F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(106, 33).addBox(0.0F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(110, 33).addBox(2.0F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
        body.addOrReplaceChild("spines", CubeListBuilder.create()
                .texOffs(80, 41).addBox(-0.5F, -3.0F, -7.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(86, 41).addBox(-0.5F, -4.0F, -3.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(92, 41).addBox(-0.5F, -3.0F, 1.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(98, 41).addBox(-0.5F, -4.0F, 5.0F, 1.0F, 4.0F, 2.0F)
                .texOffs(104, 41).addBox(-0.5F, -3.0F, 9.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.4189F, 0.0F, 0.0F));
        body.addOrReplaceChild("gills", CubeListBuilder.create()
                .texOffs(110, 41).addBox(7.0F, -2.0F, -9.0F, 0.6F, 5.0F, 0.8F)
                .texOffs(114, 41).addBox(7.0F, -2.0F, -7.2F, 0.6F, 5.0F, 0.8F)
                .texOffs(118, 41).addBox(7.0F, -2.0F, -5.4F, 0.6F, 5.0F, 0.8F)
                .texOffs(122, 41).addBox(-7.6F, -2.0F, -9.0F, 0.6F, 5.0F, 0.8F)
                .texOffs(126, 41).addBox(-7.6F, -2.0F, -7.2F, 0.6F, 5.0F, 0.8F)
                .texOffs(130, 41).addBox(-7.6F, -2.0F, -5.4F, 0.6F, 5.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("teeth", CubeListBuilder.create()
                .texOffs(134, 41).addBox(-6.6F, 0.0F, -9.5F, 0.9F, 1.8F, 0.9F)
                .texOffs(138, 41).addBox(5.7F, 0.0F, -9.5F, 0.9F, 1.8F, 0.9F)
                .texOffs(142, 41).addBox(-6.6F, 0.0F, -7.0F, 0.9F, 1.8F, 0.9F)
                .texOffs(146, 41).addBox(5.7F, 0.0F, -7.0F, 0.9F, 1.8F, 0.9F)
                .texOffs(150, 41).addBox(-5.5F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(154, 41).addBox(-3.5F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(158, 41).addBox(-1.5F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(162, 41).addBox(0.5F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(166, 41).addBox(2.5F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F)
                .texOffs(170, 41).addBox(4.5F, 0.0F, -9.8F, 0.9F, 1.6F, 0.9F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition trenchStalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 14.0F, 5.0F)
                .texOffs(26, 0).addBox(-0.5F, 0.0F, 2.5F, 1.0F, 14.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 1.047F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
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
        head.addOrReplaceChild("crest_", CubeListBuilder.create()
                .texOffs(62, 19).addBox(-0.5F, -4.0F, -5.0F, 1.0F, 5.0F, 2.0F)
                .texOffs(68, 19).addBox(-0.5F, -5.0F, -2.0F, 1.0F, 6.0F, 2.0F)
                .texOffs(74, 19).addBox(-0.5F, -4.0F, 1.0F, 1.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
        head.addOrReplaceChild("frill_l", CubeListBuilder.create()
                .texOffs(80, 19).addBox(0.0F, -3.0F, 0.0F, 5.0F, 6.0F, 0.5F),
                PartPose.offsetAndRotation(4.0F, -2.0F, 0.0F, 0.0F, -0.5934F, 0.0F));
        head.addOrReplaceChild("frill_r", CubeListBuilder.create()
                .texOffs(92, 19).addBox(-5.0F, -3.0F, 0.0F, 5.0F, 6.0F, 0.5F),
                PartPose.offsetAndRotation(-4.0F, -2.0F, 0.0F, 0.0F, 0.5934F, 0.0F));
        body.addOrReplaceChild("ridge", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-4.2F, 2.0F, -2.7F, 8.4F, 1.0F, 5.4F)
                .texOffs(30, 34).addBox(-4.2F, 5.0F, -2.7F, 8.4F, 1.0F, 5.4F)
                .texOffs(60, 34).addBox(-4.2F, 8.0F, -2.7F, 8.4F, 1.0F, 5.4F)
                .texOffs(90, 34).addBox(-4.2F, 11.0F, -2.7F, 8.4F, 1.0F, 5.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition seawalker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 5.0F, 12.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 4.0F, -6.0F));
        PartDefinition house = body.addOrReplaceChild("house", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 10.0F, 14.0F)
                .texOffs(0, 24).addBox(-8.0F, -13.0F, -8.0F, 16.0F, 3.0F, 16.0F)
                .texOffs(64, 24).addBox(-5.0F, -16.0F, -5.0F, 10.0F, 3.0F, 10.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(104, 24).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 4.0F, -5.0F, 0.0F, 0.0F, -0.2443F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(116, 24).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(0, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 4.0F, -5.0F, 0.0F, 0.0F, 0.2443F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(12, 43).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
        PartDefinition legBl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(24, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 4.0F, 5.0F, 0.0F, 0.0F, -0.2443F));
        legBl.addOrReplaceChild("shin_bl", CubeListBuilder.create()
                .texOffs(36, 43).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
        PartDefinition legBr = root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(48, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 4.0F, 5.0F, 0.0F, 0.0F, 0.2443F));
        legBr.addOrReplaceChild("shin_br", CubeListBuilder.create()
                .texOffs(60, 43).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
        house.addOrReplaceChild("chimney", CubeListBuilder.create()
                .texOffs(72, 43).addBox(3.0F, -21.0F, 2.0F, 3.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08727F));
        house.addOrReplaceChild("porch", CubeListBuilder.create()
                .texOffs(84, 43).addBox(-2.0F, -7.0F, -7.6F, 4.0F, 7.0F, 1.0F)
                .texOffs(0, 57).addBox(-7.6F, -1.4F, -8.6F, 15.2F, 1.0F, 1.6F)
                .texOffs(36, 57).addBox(-7.6F, -4.0F, -8.6F, 0.8F, 3.0F, 0.8F)
                .texOffs(40, 57).addBox(6.8F, -4.0F, -8.6F, 0.8F, 3.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("tend", CubeListBuilder.create()
                .texOffs(44, 57).addBox(-2.6F, 0.0F, 0.0F, 1.0F, 6.0F, 1.0F)
                .texOffs(48, 57).addBox(-0.5F, 0.0F, -0.4F, 1.0F, 8.0F, 1.0F)
                .texOffs(52, 57).addBox(1.6F, 0.0F, 0.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -3.0F, 0.2793F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition lurker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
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
        body.addOrReplaceChild("spikes", CubeListBuilder.create()
                .texOffs(24, 23).addBox(-5.0F, -10.0F, 1.0F, 3.0F, 6.0F, 3.0F)
                .texOffs(36, 23).addBox(1.0F, -11.0F, -1.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(50, 23).addBox(5.0F, -6.0F, -3.0F, 3.0F, 5.0F, 4.0F)
                .texOffs(64, 23).addBox(-8.0F, -3.0F, 0.0F, 3.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition brood() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -2.0F, -1.0F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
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
        head.addOrReplaceChild("mand", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-1.8F, -0.5F, -1.6F, 0.8F, 0.8F, 2.0F)
                .texOffs(6, 11).addBox(1.0F, -0.5F, -1.6F, 0.8F, 0.8F, 2.0F),
                PartPose.offset(0.0F, 1.0F, -3.0F));
        body.addOrReplaceChild("humps", CubeListBuilder.create()
                .texOffs(12, 11).addBox(-2.4F, -2.8F, 0.0F, 4.8F, 1.0F, 2.0F)
                .texOffs(26, 11).addBox(-1.9F, -2.8F, 3.0F, 3.8F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        PartDefinition foreL = armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(76, 0).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(92, 0).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 5.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(0, 16).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 16).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 5.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.0F, -11.0F, -4.0F, 2.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("hem", CubeListBuilder.create()
                .texOffs(20, 27).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        foreR.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(52, 27).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 30.0F, 1.0F)
                .texOffs(56, 27).addBox(-1.5F, -24.0F, -0.5F, 3.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 5.5F, -1.0F));
        foreL.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(64, 27).addBox(0.0F, -5.0F, -4.0F, 1.0F, 11.0F, 8.0F),
                PartPose.offset(1.0F, 1.5F, 0.0F));
        armL.addOrReplaceChild("pauld_l", CubeListBuilder.create()
                .texOffs(82, 27).addBox(-0.4F, -2.6F, -2.4F, 4.4F, 3.4F, 4.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        armR.addOrReplaceChild("pauld_r", CubeListBuilder.create()
                .texOffs(102, 27).addBox(-4.0F, -2.6F, -2.4F, 4.4F, 3.4F, 4.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cloak", CubeListBuilder.create()
                .texOffs(0, 58).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 20.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.1047F, 0.0F, 0.0F));
        body.addOrReplaceChild("belt", CubeListBuilder.create()
                .texOffs(20, 58).addBox(-4.2F, 10.5F, -2.3F, 8.4F, 1.6F, 4.6F)
                .texOffs(48, 58).addBox(-1.2F, 10.2F, -2.8F, 2.4F, 2.4F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(4.0F, -2.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(76, 0).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(92, 0).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-4.0F, -2.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(108, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 5.5F, 2.7F)
                .texOffs(0, 18).addBox(-1.6F, 4.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 18).addBox(-0.5F, 4.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 6.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(1.5F, 10.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(32, 18).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F)
                .texOffs(44, 18).addBox(-1.7F, 5.0F, -3.1F, 3.4F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(62, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offset(-1.5F, 10.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(74, 18).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 7.5F, 2.7F)
                .texOffs(86, 18).addBox(-1.7F, 5.0F, -3.1F, 3.4F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(0, 29).addBox(-5.0F, -7.5F, -5.0F, 10.0F, 1.0F, 10.0F)
                .texOffs(40, 29).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tails", CubeListBuilder.create()
                .texOffs(68, 29).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 9.0F, 5.0F),
                PartPose.offset(0.0F, 13.0F, 0.0F));
        foreR.addOrReplaceChild("lamp", CubeListBuilder.create()
                .texOffs(96, 29).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 7.5F, 0.0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(0, 43).addBox(-4.4F, -1.6F, -2.8F, 8.8F, 3.0F, 5.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("scarf", CubeListBuilder.create()
                .texOffs(30, 43).addBox(-3.8F, -1.0F, -3.0F, 7.6F, 1.8F, 6.0F)
                .texOffs(58, 43).addBox(1.0F, 0.5F, -3.0F, 2.0F, 8.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.06981F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition hayruler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, 0.0F, -3.5F, 12.0F, 18.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.06981F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -11.0F, -0.24F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(70, 0).addBox(0.0F, -1.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(6.0F, -10.5F, 0.0F));
        PartDefinition foreL = armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 9.5F, 3.7F),
                PartPose.offsetAndRotation(2.0F, 7.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(102, 0).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(-6.0F, -10.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(118, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 9.5F, 3.7F),
                PartPose.offsetAndRotation(-2.0F, 7.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(134, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(2.0F, 6.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(150, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 9.5F, 3.7F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(166, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F),
                PartPose.offset(-2.0F, 6.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(182, 0).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 9.5F, 3.7F),
                PartPose.offset(0.0F, 9.0F, 0.0F));
        head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(198, 0).addBox(-1.5F, -1.0F, -5.0F, 3.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -4.0F, 0.3491F, 0.0F, 0.0F));
        head.addOrReplaceChild("straw", CubeListBuilder.create()
                .texOffs(214, 0).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 2.0F, 10.0F)
                .texOffs(0, 25).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        foreL.addOrReplaceChild("fin_gl", CubeListBuilder.create()
                .texOffs(24, 25).addBox(-2.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(28, 25).addBox(0.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(32, 25).addBox(1.5F, 0.0F, 0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 8.5F, 0.0F));
        foreR.addOrReplaceChild("fin_gr", CubeListBuilder.create()
                .texOffs(36, 25).addBox(-2.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(40, 25).addBox(0.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F)
                .texOffs(44, 25).addBox(1.5F, 0.0F, 0.5F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 8.5F, 0.0F));
        foreL.addOrReplaceChild("wrist_l", CubeListBuilder.create()
                .texOffs(48, 25).addBox(-2.6F, 5.5F, -2.6F, 5.2F, 1.2F, 5.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        foreR.addOrReplaceChild("wrist_r", CubeListBuilder.create()
                .texOffs(72, 25).addBox(-2.6F, 5.5F, -2.6F, 5.2F, 1.2F, 5.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tufts", CubeListBuilder.create()
                .texOffs(96, 25).addBox(-7.5F, -1.5F, -3.0F, 4.0F, 3.0F, 6.0F)
                .texOffs(116, 25).addBox(3.5F, -1.5F, -3.0F, 4.0F, 3.0F, 6.0F)
                .texOffs(136, 25).addBox(-6.4F, 16.0F, -4.0F, 12.8F, 3.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(178, 25).addBox(-5.0F, -4.0F, -5.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(182, 25).addBox(-1.0F, -6.0F, -5.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(186, 25).addBox(4.0F, -4.0F, -5.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(190, 25).addBox(-5.0F, -6.0F, 4.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(194, 25).addBox(0.0F, -4.0F, 4.0F, 1.0F, 5.0F, 1.0F)
                .texOffs(198, 25).addBox(4.0F, -6.0F, 4.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offset(0.0F, -10.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    static LayerDefinition commuter() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(80, 0).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(96, 0).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(0, 16).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 16).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        foreR.addOrReplaceChild("case", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 7.5F, 0.0F));
        head.addOrReplaceChild("brim", CubeListBuilder.create()
                .texOffs(20, 27).addBox(-4.5F, -7.5F, -4.5F, 9.0F, 1.0F, 9.0F)
                .texOffs(56, 27).addBox(-3.5F, -11.0F, -3.5F, 7.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("coatt", CubeListBuilder.create()
                .texOffs(84, 27).addBox(-4.3F, -0.5F, -2.3F, 8.6F, 6.0F, 4.6F),
                PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("lapel", CubeListBuilder.create()
                .texOffs(112, 27).addBox(-3.0F, -0.3F, -2.6F, 2.0F, 6.0F, 0.7F)
                .texOffs(118, 27).addBox(1.0F, -0.3F, -2.6F, 2.0F, 6.0F, 0.7F)
                .texOffs(0, 41).addBox(-3.9F, -0.8F, -2.7F, 7.8F, 1.4F, 5.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition luckyCrane() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-0.5F, -6.0F, -1.0F, 1.0F, 7.0F, 2.0F)
                .texOffs(28, 0).addBox(-0.5F, -7.0F, -4.0F, 1.0F, 2.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, -3.0F, -0.6109F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 4.0F, 0.6109F, 0.0F, 0.0F));
        PartDefinition wingL = root.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(52, 0).addBox(0.0F, -0.3F, -3.0F, 9.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(1.5F, 17.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
        PartDefinition wingR = root.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-9.0F, -0.3F, -3.0F, 9.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(-1.5F, 17.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
        wingL.addOrReplaceChild("tip_wl", CubeListBuilder.create()
                .texOffs(108, 0).addBox(0.0F, -0.3F, -2.0F, 4.0F, 0.8F, 3.0F),
                PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.384F));
        wingR.addOrReplaceChild("tip_wr", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-4.0F, -0.3F, -2.0F, 4.0F, 0.8F, 3.0F),
                PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.384F));
        head.addOrReplaceChild("beak", CubeListBuilder.create()
                .texOffs(14, 10).addBox(-0.4F, -6.6F, -6.0F, 0.8F, 0.8F, 2.4F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(56, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(4.0F, 1.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(80, 0).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(96, 0).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-4.0F, 1.5F, 0.0F));
        armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(112, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 4.5F, 2.7F)
                .texOffs(0, 16).addBox(-1.6F, 3.5F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(16, 16).addBox(-0.5F, 3.5F, -2.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, 4.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(2.0F, 12.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(52, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-2.0F, 12.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(90, 16).addBox(-1.85F, -0.5F, -1.85F, 3.7F, 6.5F, 3.7F)
                .texOffs(106, 16).addBox(-2.2F, 4.0F, -3.6F, 4.4F, 2.0F, 5.8F),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        head.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-4.4F, -8.4F, -4.4F, 8.8F, 4.0F, 8.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("bag", CubeListBuilder.create()
                .texOffs(36, 27).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 4.0F),
                PartPose.offset(0.0F, 3.0F, 2.0F));
        head.addOrReplaceChild("features", CubeListBuilder.create()
                .texOffs(58, 27).addBox(-0.5F, -4.5F, -4.8F, 1.0F, 1.8F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("drape", CubeListBuilder.create()
                .texOffs(62, 27).addBox(-4.6F, -1.4F, -2.9F, 9.2F, 3.0F, 5.8F)
                .texOffs(94, 27).addBox(-4.3F, 10.6F, -2.3F, 8.6F, 2.0F, 4.6F)
                .texOffs(0, 40).addBox(-3.4F, 6.5F, -2.7F, 6.8F, 3.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("chain", CubeListBuilder.create()
                .texOffs(16, 40).addBox(-1.6F, 1.4F, -3.1F, 3.2F, 0.7F, 0.6F)
                .texOffs(26, 40).addBox(-0.7F, 2.0F, -3.2F, 1.4F, 1.6F, 0.6F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
                .texOffs(62, 0).addBox(0.0F, -1.5F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(4.0F, -5.5F, 0.0F));
        PartDefinition foreL = armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F),
                PartPose.offsetAndRotation(1.5F, 8.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(-4.0F, -5.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F),
                PartPose.offsetAndRotation(-1.5F, 8.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(1.5F, 8.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 8.5F, 2.7F)
                .texOffs(12, 20).addBox(-1.7F, 6.0F, -3.1F, 3.4F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(30, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-1.5F, 8.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(42, 20).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 8.5F, 2.7F)
                .texOffs(54, 20).addBox(-1.7F, 6.0F, -3.1F, 3.4F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        head.addOrReplaceChild("hatp", CubeListBuilder.create()
                .texOffs(72, 20).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 2.0F, 6.0F)
                .texOffs(96, 20).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 3.0F, 4.0F)
                .texOffs(112, 20).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
        foreL.addOrReplaceChild("palm_l", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(20, 32).addBox(-2.0F, 2.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(24, 32).addBox(0.0F, 2.0F, -2.0F, 1.0F, 3.5F, 1.0F)
                .texOffs(28, 32).addBox(1.0F, 2.0F, 1.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(32, 32).addBox(-1.0F, 1.9F, -0.5F, 2.0F, 0.4F, 2.0F),
                PartPose.offset(0.0F, 9.5F, 0.0F));
        foreR.addOrReplaceChild("palm_r", CubeListBuilder.create()
                .texOffs(40, 32).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 2.0F, 5.0F)
                .texOffs(60, 32).addBox(1.0F, 2.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(64, 32).addBox(-1.0F, 2.0F, -2.0F, 1.0F, 3.5F, 1.0F)
                .texOffs(68, 32).addBox(-2.0F, 2.0F, 1.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(72, 32).addBox(-1.0F, 1.9F, -0.5F, 2.0F, 0.4F, 2.0F),
                PartPose.offset(0.0F, 9.5F, 0.0F));
        body.addOrReplaceChild("ruff", CubeListBuilder.create()
                .texOffs(80, 32).addBox(-5.0F, -1.0F, -4.0F, 10.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tummy", CubeListBuilder.create()
                .texOffs(0, 42).addBox(-3.0F, 6.0F, -3.4F, 6.0F, 7.0F, 1.2F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("pomp", CubeListBuilder.create()
                .texOffs(16, 42).addBox(-0.9F, 3.0F, -3.3F, 1.8F, 1.8F, 1.0F)
                .texOffs(22, 42).addBox(-0.9F, 8.0F, -4.2F, 1.8F, 1.8F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition kitty() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 17.0F, 3.0F)
                .texOffs(18, 0).addBox(-3.6F, -0.5F, -1.8F, 7.2F, 2.5F, 3.6F)
                .texOffs(42, 0).addBox(-2.4F, 13.0F, -1.3F, 4.8F, 4.0F, 2.6F),
                PartPose.offset(0.0F, -15.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(58, 0).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offset(0.0F, -15.0F, 0.0F));
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(82, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offset(3.0F, -13.5F, 0.0F));
        PartDefinition foreL = armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 13.5F, 1.7F),
                PartPose.offsetAndRotation(1.0F, 10.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(98, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offset(-3.0F, -13.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(106, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 13.5F, 1.7F),
                PartPose.offsetAndRotation(-1.0F, 10.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(114, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offset(1.0F, 2.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 11.5F, 1.7F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(8, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F),
                PartPose.offset(-1.0F, 2.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 11.5F, 1.7F),
                PartPose.offset(0.0F, 11.0F, 0.0F));
        foreL.addOrReplaceChild("fin_kl", CubeListBuilder.create()
                .texOffs(24, 20).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 6.0F, 1.0F)
                .texOffs(28, 20).addBox(0.4F, 0.0F, -1.0F, 1.0F, 7.0F, 1.0F)
                .texOffs(32, 20).addBox(0.0F, 0.0F, 0.6F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 12.5F, 0.0F));
        foreR.addOrReplaceChild("fin_kr", CubeListBuilder.create()
                .texOffs(36, 20).addBox(0.0F, 0.0F, -1.0F, 1.0F, 6.0F, 1.0F)
                .texOffs(40, 20).addBox(-1.4F, 0.0F, -1.0F, 1.0F, 7.0F, 1.0F)
                .texOffs(44, 20).addBox(-1.0F, 0.0F, 0.6F, 1.0F, 6.0F, 1.0F),
                PartPose.offset(0.0F, 12.5F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition perfected() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition seg0 = root.addOrReplaceChild("seg0", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offset(0.0F, -3.0F, 0.0F));
        PartDefinition seg1 = root.addOrReplaceChild("seg1", CubeListBuilder.create()
                .texOffs(20, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, -1.53F, 0.0F, 0.0F, 0.0F, 0.5236F));
        PartDefinition seg2 = root.addOrReplaceChild("seg2", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(9.53F, 2.5F, 0.0F, 0.0F, 0.0F, 1.047F));
        PartDefinition seg3 = root.addOrReplaceChild("seg3", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(11.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.571F));
        PartDefinition seg4 = root.addOrReplaceChild("seg4", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(9.53F, 13.5F, 0.0F, 0.0F, 0.0F, 2.094F));
        PartDefinition seg5 = root.addOrReplaceChild("seg5", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(5.5F, 17.53F, 0.0F, 0.0F, 0.0F, 2.618F));
        PartDefinition seg6 = root.addOrReplaceChild("seg6", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 3.142F));
        PartDefinition seg7 = root.addOrReplaceChild("seg7", CubeListBuilder.create()
                .texOffs(20, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-5.5F, 17.53F, 0.0F, 0.0F, 0.0F, 3.665F));
        PartDefinition seg8 = root.addOrReplaceChild("seg8", CubeListBuilder.create()
                .texOffs(40, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-9.53F, 13.5F, 0.0F, 0.0F, 0.0F, 4.189F));
        PartDefinition seg9 = root.addOrReplaceChild("seg9", CubeListBuilder.create()
                .texOffs(60, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-11.0F, 8.0F, 0.0F, 0.0F, 0.0F, 4.712F));
        PartDefinition seg10 = root.addOrReplaceChild("seg10", CubeListBuilder.create()
                .texOffs(80, 6).addBox(-3.2F, -1.5F, -1.5F, 6.4F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-9.53F, 2.5F, 0.0F, 0.0F, 0.0F, 5.236F));
        PartDefinition seg11 = root.addOrReplaceChild("seg11", CubeListBuilder.create()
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
        seg0.addOrReplaceChild("ray0", CubeListBuilder.create()
                .texOffs(112, 12).addBox(-0.6F, -7.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg1.addOrReplaceChild("ray1", CubeListBuilder.create()
                .texOffs(120, 12).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg2.addOrReplaceChild("ray2", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg3.addOrReplaceChild("ray3", CubeListBuilder.create()
                .texOffs(8, 21).addBox(-0.6F, -7.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg4.addOrReplaceChild("ray4", CubeListBuilder.create()
                .texOffs(16, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg5.addOrReplaceChild("ray5", CubeListBuilder.create()
                .texOffs(24, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg6.addOrReplaceChild("ray6", CubeListBuilder.create()
                .texOffs(32, 21).addBox(-0.6F, -7.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg7.addOrReplaceChild("ray7", CubeListBuilder.create()
                .texOffs(40, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg8.addOrReplaceChild("ray8", CubeListBuilder.create()
                .texOffs(48, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg9.addOrReplaceChild("ray9", CubeListBuilder.create()
                .texOffs(56, 21).addBox(-0.6F, -7.0F, -0.6F, 1.2F, 7.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg10.addOrReplaceChild("ray10", CubeListBuilder.create()
                .texOffs(64, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
        seg11.addOrReplaceChild("ray11", CubeListBuilder.create()
                .texOffs(72, 21).addBox(-0.6F, -4.0F, -0.6F, 1.2F, 4.0F, 1.2F),
                PartPose.offset(0.0F, -1.5F, 0.0F));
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
                .texOffs(88, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 17.0F, 3.0F)
                .texOffs(100, 24).addBox(-1.6F, 15.5F, -1.6F, 1.0F, 5.0F, 1.0F)
                .texOffs(104, 24).addBox(0.6F, 15.5F, -1.6F, 1.0F, 5.0F, 1.0F)
                .texOffs(108, 24).addBox(-0.5F, 15.5F, 1.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(8.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
        root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(112, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 17.0F, 3.0F)
                .texOffs(124, 24).addBox(-1.6F, 15.5F, -1.6F, 1.0F, 5.0F, 1.0F)
                .texOffs(0, 44).addBox(0.6F, 15.5F, -1.6F, 1.0F, 5.0F, 1.0F)
                .texOffs(4, 44).addBox(-0.5F, 15.5F, 1.0F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-8.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
        PartDefinition grab0 = body.addOrReplaceChild("grab0", CubeListBuilder.create()
                .texOffs(8, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 4.0F, -2.0F, -1.222F, 0.0F, -0.3491F));
        PartDefinition grab1 = body.addOrReplaceChild("grab1", CubeListBuilder.create()
                .texOffs(16, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 6.0F, -2.0F, -1.222F, 0.0F, 0.5236F));
        PartDefinition grab2 = body.addOrReplaceChild("grab2", CubeListBuilder.create()
                .texOffs(24, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 8.0F, -2.0F, -1.222F, 0.0F, -0.6981F));
        PartDefinition grab3 = body.addOrReplaceChild("grab3", CubeListBuilder.create()
                .texOffs(32, 44).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 10.0F, -2.0F, -1.222F, 0.0F, 0.8727F));
        root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(40, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(4.0F, 18.0F, 1.0F));
        root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(56, 44).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-4.0F, 18.0F, 1.0F));
        body.addOrReplaceChild("claws", CubeListBuilder.create()
                .texOffs(72, 44).addBox(-6.0F, -2.0F, 2.0F, 3.0F, 4.0F, 3.0F)
                .texOffs(84, 44).addBox(3.0F, -3.0F, 2.0F, 3.0F, 5.0F, 3.0F)
                .texOffs(96, 44).addBox(-1.5F, -3.5F, 3.0F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        grab0.addOrReplaceChild("hooks0", CubeListBuilder.create()
                .texOffs(108, 44).addBox(-1.2F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(112, 44).addBox(0.4F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(116, 44).addBox(-0.4F, -0.5F, 0.6F, 0.8F, 4.0F, 0.8F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        grab1.addOrReplaceChild("hooks1", CubeListBuilder.create()
                .texOffs(120, 44).addBox(-1.2F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(124, 44).addBox(0.4F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(0, 60).addBox(-0.4F, -0.5F, 0.6F, 0.8F, 4.0F, 0.8F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        grab2.addOrReplaceChild("hooks2", CubeListBuilder.create()
                .texOffs(4, 60).addBox(-1.2F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(8, 60).addBox(0.4F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(12, 60).addBox(-0.4F, -0.5F, 0.6F, 0.8F, 4.0F, 0.8F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        grab3.addOrReplaceChild("hooks3", CubeListBuilder.create()
                .texOffs(16, 60).addBox(-1.2F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(20, 60).addBox(0.4F, -0.5F, -1.0F, 0.8F, 4.0F, 0.8F)
                .texOffs(24, 60).addBox(-0.4F, -0.5F, 0.6F, 0.8F, 4.0F, 0.8F),
                PartPose.offset(0.0F, 14.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition bilgeCrawler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 9.0F)
                .texOffs(34, 0).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 1.0F, 7.0F),
                PartPose.offset(0.0F, 17.0F, -2.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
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
        head.addOrReplaceChild("feel_l", CubeListBuilder.create()
                .texOffs(18, 25).addBox(-0.3F, 0.0F, -8.0F, 0.6F, 0.6F, 8.0F),
                PartPose.offsetAndRotation(2.0F, -2.5F, -4.5F, -0.4189F, -0.384F, 0.0F));
        head.addOrReplaceChild("feel_r", CubeListBuilder.create()
                .texOffs(36, 25).addBox(-0.3F, 0.0F, -8.0F, 0.6F, 0.6F, 8.0F),
                PartPose.offsetAndRotation(-2.0F, -2.5F, -4.5F, -0.4189F, 0.384F, 0.0F));
        body.addOrReplaceChild("plates", CubeListBuilder.create()
                .texOffs(54, 25).addBox(-4.4F, -3.6F, -4.0F, 8.8F, 2.0F, 2.0F)
                .texOffs(76, 25).addBox(-4.4F, -3.6F, -1.0F, 8.8F, 2.0F, 2.0F)
                .texOffs(98, 25).addBox(-4.4F, -3.6F, 2.0F, 8.8F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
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
        PartDefinition armL = root.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(46, 0).addBox(0.0F, -1.5F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(3.5F, -10.5F, 0.0F));
        armL.addOrReplaceChild("fore_l", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 8.5F, 1.7F)
                .texOffs(62, 0).addBox(-1.1F, 7.5F, -1.1F, 2.2F, 2.5F, 2.2F)
                .texOffs(74, 0).addBox(-0.5F, 7.5F, -2.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 8.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition armR = root.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-2.0F, -1.5F, -1.0F, 2.0F, 10.0F, 2.0F),
                PartPose.offset(-3.5F, -10.5F, 0.0F));
        PartDefinition foreR = armR.addOrReplaceChild("fore_r", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.85F, -0.5F, -0.85F, 1.7F, 8.5F, 1.7F)
                .texOffs(94, 0).addBox(-1.1F, 7.5F, -1.1F, 2.2F, 2.5F, 2.2F)
                .texOffs(106, 0).addBox(-0.5F, 7.5F, -2.0F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 8.5F, 0.0F, -0.1571F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(1.5F, 4.0F, 0.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F)
                .texOffs(12, 20).addBox(-1.7F, 8.0F, -3.1F, 3.4F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(30, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(-1.5F, 4.0F, 0.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(42, 20).addBox(-1.35F, -0.5F, -1.35F, 2.7F, 10.5F, 2.7F)
                .texOffs(54, 20).addBox(-1.7F, 8.0F, -3.1F, 3.4F, 2.0F, 4.8F),
                PartPose.offset(0.0F, 10.0F, 0.0F));
        head.addOrReplaceChild("cap10", CubeListBuilder.create()
                .texOffs(72, 20).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 1.0F, 8.0F)
                .texOffs(104, 20).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 2.0F, 4.0F)
                .texOffs(0, 34).addBox(-3.6F, 7.4F, -3.6F, 7.2F, 1.0F, 7.2F),
                PartPose.offset(0.0F, -8.0F, 0.0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(32, 34).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 10.0F, 5.0F),
                PartPose.offset(0.0F, 15.0F, 0.0F));
        foreR.addOrReplaceChild("pole", CubeListBuilder.create()
                .texOffs(58, 34).addBox(-0.5F, -26.0F, -3.0F, 1.0F, 36.0F, 1.0F)
                .texOffs(62, 34).addBox(-1.5F, -29.0F, -4.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 8.5F, 0.0F));
        body.addOrReplaceChild("scarf", CubeListBuilder.create()
                .texOffs(74, 34).addBox(-3.9F, -0.9F, -2.6F, 7.8F, 2.2F, 5.2F)
                .texOffs(102, 34).addBox(1.2F, 1.0F, -2.7F, 1.8F, 8.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(108, 34).addBox(-4.2F, 0.0F, 0.0F, 8.4F, 13.0F, 0.8F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.1222F, 0.0F, 0.0F));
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
        body.addOrReplaceChild("drips", CubeListBuilder.create()
                .texOffs(56, 19).addBox(-3.6F, 1.0F, -2.9F, 1.0F, 7.0F, 1.0F)
                .texOffs(60, 19).addBox(1.5F, -1.0F, -2.9F, 1.0F, 5.0F, 1.0F)
                .texOffs(64, 19).addBox(2.4F, 3.0F, 1.9F, 1.0F, 8.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("rim", CubeListBuilder.create()
                .texOffs(68, 19).addBox(-6.0F, 0.2F, -6.0F, 12.0F, 0.8F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 0.0F, 0.6981F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition howler() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, -3.0F, -5.0F, 7.0F, 7.0F, 8.0F)
                .texOffs(30, 0).addBox(-2.5F, -2.0F, 3.0F, 5.0F, 5.0F, 7.0F)
                .texOffs(54, 0).addBox(-0.5F, -4.6F, -4.0F, 1.0F, 2.6F, 1.0F)
                .texOffs(58, 0).addBox(-0.5F, -5.6F, -1.4F, 1.0F, 2.6F, 1.0F)
                .texOffs(62, 0).addBox(-0.5F, -4.6F, 1.2F, 1.0F, 2.6F, 1.0F)
                .texOffs(66, 0).addBox(-0.5F, -5.6F, 3.8F, 1.0F, 2.6F, 1.0F)
                .texOffs(70, 0).addBox(-0.5F, -4.6F, 6.4F, 1.0F, 2.6F, 1.0F)
                .texOffs(74, 0).addBox(-3.8F, -1.0F, -4.0F, 7.6F, 4.0F, 1.0F)
                .texOffs(92, 0).addBox(-3.8F, -1.0F, -1.8F, 7.6F, 4.0F, 1.0F)
                .texOffs(110, 0).addBox(-3.8F, -1.0F, 0.4F, 7.6F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, -1.0F, -0.1745F, 0.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 4.0F, 4.0F)
                .texOffs(14, 15).addBox(-3.0F, -5.0F, -7.0F, 6.0F, 4.5F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 5.5F, -6.0F, -0.3142F, 0.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(42, 15).addBox(-2.6F, 0.0F, -6.4F, 5.2F, 1.6F, 6.8F)
                .texOffs(68, 15).addBox(-2.0F, -0.3F, -5.8F, 4.0F, 0.4F, 5.0F)
                .texOffs(86, 15).addBox(-2.4F, -1.3F, -6.2F, 0.7F, 1.4F, 0.7F)
                .texOffs(90, 15).addBox(-0.9F, -1.3F, -6.2F, 0.7F, 1.4F, 0.7F)
                .texOffs(94, 15).addBox(0.3F, -1.3F, -6.2F, 0.7F, 1.4F, 0.7F)
                .texOffs(98, 15).addBox(1.7F, -1.3F, -6.2F, 0.7F, 1.4F, 0.7F)
                .texOffs(102, 15).addBox(-2.5F, -1.1F, -4.4F, 0.6F, 1.2F, 0.6F)
                .texOffs(106, 15).addBox(-2.5F, -1.1F, -2.6F, 0.6F, 1.2F, 0.6F)
                .texOffs(110, 15).addBox(1.9F, -1.1F, -4.4F, 0.6F, 1.2F, 0.6F)
                .texOffs(114, 15).addBox(1.9F, -1.1F, -2.6F, 0.6F, 1.2F, 0.6F),
                PartPose.offsetAndRotation(0.0F, -0.6F, -0.5F, 0.6632F, 0.0F, 0.0F));
        head.addOrReplaceChild("ears", CubeListBuilder.create()
                .texOffs(118, 15).addBox(-3.4F, -3.5F, 0.0F, 1.4F, 4.0F, 1.0F)
                .texOffs(0, 28).addBox(2.0F, -3.5F, 0.0F, 1.4F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
        PartDefinition legL = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(6, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(3.6F, 9.0F, -5.0F));
        legL.addOrReplaceChild("shin_l", CubeListBuilder.create()
                .texOffs(14, 28).addBox(-0.9F, -0.5F, -0.9F, 1.8F, 7.5F, 1.8F)
                .texOffs(22, 28).addBox(-1.3F, 5.6F, -2.4F, 0.8F, 1.4F, 2.2F)
                .texOffs(30, 28).addBox(-0.4F, 5.6F, -2.8F, 0.8F, 1.4F, 2.2F)
                .texOffs(38, 28).addBox(0.5F, 5.6F, -2.4F, 0.8F, 1.4F, 2.2F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition legR = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(46, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(-3.6F, 9.0F, -5.0F));
        legR.addOrReplaceChild("shin_r", CubeListBuilder.create()
                .texOffs(54, 28).addBox(-0.9F, -0.5F, -0.9F, 1.8F, 7.5F, 1.8F)
                .texOffs(62, 28).addBox(-1.3F, 5.6F, -2.4F, 0.8F, 1.4F, 2.2F)
                .texOffs(70, 28).addBox(-0.4F, 5.6F, -2.8F, 0.8F, 1.4F, 2.2F)
                .texOffs(78, 28).addBox(0.5F, 5.6F, -2.4F, 0.8F, 1.4F, 2.2F),
                PartPose.offset(0.0F, 8.0F, 0.0F));
        PartDefinition legBl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create()
                .texOffs(86, 28).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.5F),
                PartPose.offsetAndRotation(2.6F, 9.5F, 7.0F, -0.2443F, 0.0F, 0.0F));
        legBl.addOrReplaceChild("shin_bl", CubeListBuilder.create()
                .texOffs(100, 28).addBox(-0.9F, -0.5F, -0.9F, 1.8F, 7.2F, 1.8F)
                .texOffs(108, 28).addBox(-1.2F, 5.8F, -3.0F, 2.4F, 1.1F, 3.6F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 1.0F, 0.2443F, 0.0F, 0.0F));
        PartDefinition legBr = root.addOrReplaceChild("leg_br", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.5F),
                PartPose.offsetAndRotation(-2.6F, 9.5F, 7.0F, -0.2443F, 0.0F, 0.0F));
        legBr.addOrReplaceChild("shin_br", CubeListBuilder.create()
                .texOffs(14, 40).addBox(-0.9F, -0.5F, -0.9F, 1.8F, 7.2F, 1.8F)
                .texOffs(22, 40).addBox(-1.2F, 5.8F, -3.0F, 2.4F, 1.1F, 3.6F),
                PartPose.offsetAndRotation(0.0F, 7.5F, 1.0F, 0.2443F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(36, 40).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 9.0F, -0.6632F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private CreatureShapes() {}
}
