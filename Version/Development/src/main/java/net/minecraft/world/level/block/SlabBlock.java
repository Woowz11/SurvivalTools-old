package net.minecraft.world.level.block;

import javax.annotation.Nullable;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlabBlock extends Block implements SimpleWaterloggedBlock {
   public static final EnumProperty<SlabType> TYPE = BlockStateProperties.SLAB_TYPE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final VoxelShape BOTTOM_SHAPE = Block.box(0 ,0 ,0 ,16,8 ,16);
   protected static final VoxelShape TOP_SHAPE    = Block.box(0 ,8 ,0 ,16,16,16);
   protected static final VoxelShape RIGHT_SHAPE  = Block.box(8 ,0 ,0 ,16,16,16);
   protected static final VoxelShape LEFT_SHAPE   = Block.box(0 ,0 ,0 ,8 ,16,16);
   protected static final VoxelShape FRONT_SHAPE  = Block.box(0 ,0 ,0 ,16,16,8 );
   protected static final VoxelShape BACK_SHAPE   = Block.box(0 ,0 ,8 ,16,16,16);

   public SlabBlock(BlockBehaviour.Properties p_56359_) {
      super(p_56359_);
      this.registerDefaultState(this.defaultBlockState().setValue(TYPE, SlabType.BOTTOM).setValue(WATERLOGGED, Boolean.valueOf(false)));
   }

   public boolean useShapeForLightOcclusion(BlockState p_56395_) {
      return true;// p_56395_.getValue(TYPE) != SlabType.DOUBLE;
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> p_56388_) {
      p_56388_.add(TYPE, WATERLOGGED);
   }

   public VoxelShape getShape(BlockState p_56390_, BlockGetter p_56391_, BlockPos p_56392_, CollisionContext p_56393_) {
      SlabType slabtype = p_56390_.getValue(TYPE);
      switch (slabtype) {
         case TOP:
            return TOP_SHAPE;
         case BOTTOM:
            return BOTTOM_SHAPE;
         case RIGHT:
            return RIGHT_SHAPE;
         case LEFT:
            return LEFT_SHAPE;
         case FRONT:
            return FRONT_SHAPE;
         case BACK:
            return BACK_SHAPE;
      }
      return Shapes.block();
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext BPC) {
      BlockPos Pos = BPC.getClickedPos();
      FluidState FS = BPC.getLevel().getFluidState(Pos);
      BlockState BS = (this.defaultBlockState().setValue(TYPE, SlabType.BOTTOM)).setValue(WATERLOGGED,FS.getType() == Fluids.WATER);
      Direction Dir = BPC.getClickedFace();
      boolean AlsoSlab = BPC.getLevel().getBlockState(Pos).getBlock().getDescriptionId().equals(this.getDescriptionId());
      BlockState Result = BS.setValue(TYPE, SlabType.FromDirection(Dir));

      if(AlsoSlab) {
         if (BPC.getLevel().getBlockState(Pos).getValue(TYPE) == Result.getValue(TYPE)) {
            return BuiltInRegistries.BLOCK.get(new ResourceLocation(this.getID().replace("_slab",""))).defaultBlockState();
         }
      }

      return Result;
   }

   public boolean canBeReplaced(BlockState p_56373_, BlockPlaceContext BPC) {
      boolean AlsoSlab = BPC.getBlockInHand().getDescriptionId().equals(this.getDescriptionId());
      if(AlsoSlab){
         SlabType ST = SlabType.FromDirection(BPC.getClickedFace());
         return ST == p_56373_.getValue(TYPE);
      }else {
         return false;
      }
   }

   public FluidState getFluidState(BlockState p_56397_) {
      return p_56397_.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(p_56397_);
   }

   public boolean placeLiquid(LevelAccessor p_56368_, BlockPos p_56369_, BlockState p_56370_, FluidState p_56371_) {
      return SimpleWaterloggedBlock.super.placeLiquid(p_56368_, p_56369_, p_56370_, p_56371_);
   }

   public boolean canPlaceLiquid(@Nullable Player p_299468_, BlockGetter p_56363_, BlockPos p_56364_, BlockState p_56365_, Fluid p_56366_) {
      return SimpleWaterloggedBlock.super.canPlaceLiquid(p_299468_, p_56363_, p_56364_, p_56365_, p_56366_);
   }

   public BlockState updateShape(BlockState p_56381_, Direction p_56382_, BlockState p_56383_, LevelAccessor p_56384_, BlockPos p_56385_, BlockPos p_56386_) {
      if (p_56381_.getValue(WATERLOGGED)) {
         p_56384_.scheduleTick(p_56385_, Fluids.WATER, Fluids.WATER.getTickDelay(p_56384_));
      }

      return super.updateShape(p_56381_, p_56382_, p_56383_, p_56384_, p_56385_, p_56386_);
   }

   /*public boolean isPathfindable(BlockState p_56376_, BlockGetter p_56377_, BlockPos p_56378_, PathComputationType p_56379_) {
      LogUtils.getLogger().info("CHECK CAN ENTITY PATH SLAB " + p_56379_.name());
      return true;//super.isPathfindable(p_56376_, p_56377_, p_56378_, p_56379_);
      /*switch (p_56379_) {
         case LAND:
            return true;
         case WATER:
            return p_56377_.getFluidState(p_56378_).is(FluidTags.WATER);
         case AIR:
            return false;
         default:
            return false;
      }*/
   //}
}