package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StairBlock extends Block implements SimpleWaterloggedBlock {
   public static final DirectionProperty         FACING   = HorizontalDirectionalBlock.FACING;
   public static final EnumProperty<HalfSide>    HALFSIDE = BlockStateProperties.HALFSIDE;
   public static final BooleanProperty     WATERLOGGED    = BlockStateProperties.WATERLOGGED;
   private final Block base;
   private final BlockState baseState;

   private static VoxelShape BOTTOM_B_COLLISION = Block.boxTwo(0,0,0,16,8 ,16,0,8,8,16,16,16);
   private static VoxelShape BOTTOM_F_COLLISION = Block.boxTwo(0,0,0,16,8 ,16,0,8,0,16,16,8 );
   private static VoxelShape BOTTOM_R_COLLISION = Block.boxTwo(0,0,0,16,8 ,16,8,8,0,16,16,16);
   private static VoxelShape BOTTOM_L_COLLISION = Block.boxTwo(0,0,0,16,8 ,16,0,8,0,8 ,16,16);
   private static VoxelShape TOP_B_COLLISION    = Block.boxTwo(0,8,0,16,16,16,0,0,8,16,8 ,16);
   private static VoxelShape TOP_F_COLLISION    = Block.boxTwo(0,8,0,16,16,16,0,0,0,16,8 ,8 );
   private static VoxelShape TOP_R_COLLISION    = Block.boxTwo(0,8,0,16,16,16,8,0,0,16,8 ,16);
   private static VoxelShape TOP_L_COLLISION    = Block.boxTwo(0,8,0,16,16,16,0,0,0,8 ,8 ,16);

   private static VoxelShape RIGHT_COLLISION    = Block.boxTwo(8,0,0,16,16,16,0,0,8,8 ,16,16);
   private static VoxelShape LEFT_COLLISION     = Block.boxTwo(0,0,0,8 ,16,16,8,0,0,16,16,8 );
   private static VoxelShape FRONT_COLLISION    = Block.boxTwo(0,0,0,16,16,8 ,8,0,8,16,16,16);
   private static VoxelShape BACK_COLLISION     = Block.boxTwo(0,0,8,16,16,16,0,0,0,8 ,16,8 );

   public StairBlock(BlockState p_56862_, BlockBehaviour.Properties p_56863_) {
      super(p_56863_);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALFSIDE, HalfSide.BOTTOM).setValue(WATERLOGGED, Boolean.valueOf(false)));
      this.base = p_56862_.getBlock();
      this.baseState = p_56862_;
   }

   public boolean useShapeForLightOcclusion(BlockState p_56967_) { return true; }

   public VoxelShape getShape(BlockState p_56956_, BlockGetter p_56957_, BlockPos p_56958_, CollisionContext p_56959_) {
      switch (p_56956_.getValue(HALFSIDE)){
         case SIDE:
            switch (p_56956_.getValue(FACING)){
               case NORTH:
                  return FRONT_COLLISION;
               case SOUTH:
                  return BACK_COLLISION;
               case EAST:
                  return RIGHT_COLLISION;
               case WEST:
                  return LEFT_COLLISION;
            }
            break;
         case TOP:
            switch (p_56956_.getValue(FACING)){
               case NORTH:
                  return TOP_F_COLLISION;
               case SOUTH:
                  return TOP_B_COLLISION;
               case EAST:
                  return TOP_R_COLLISION;
               case WEST:
                  return TOP_L_COLLISION;
            }
            break;
         default:
            switch (p_56956_.getValue(FACING)){
               case NORTH:
                  return BOTTOM_F_COLLISION;
               case SOUTH:
                  return BOTTOM_B_COLLISION;
               case EAST:
                  return BOTTOM_R_COLLISION;
               case WEST:
                  return BOTTOM_L_COLLISION;
            }
            break;
      }
      return Shapes.block();
   }

   public void animateTick(BlockState p_222518_, Level p_222519_, BlockPos p_222520_, RandomSource p_222521_) {
      this.base.animateTick(p_222518_, p_222519_, p_222520_, p_222521_);
   }

   public void attack(BlockState p_56896_, Level p_56897_, BlockPos p_56898_, Player p_56899_) {
      this.baseState.attack(p_56897_, p_56898_, p_56899_);
   }

   public void destroy(LevelAccessor p_56882_, BlockPos p_56883_, BlockState p_56884_) {
      this.base.destroy(p_56882_, p_56883_, p_56884_);
   }

   public float getExplosionResistance() { return this.base.getExplosionResistance(); }

   public void onPlace(BlockState p_56961_, Level p_56962_, BlockPos p_56963_, BlockState p_56964_, boolean p_56965_) {
      if (!p_56961_.is(p_56961_.getBlock())) {
         p_56962_.neighborChanged(this.baseState, p_56963_, Blocks.AIR, p_56963_, false);
         this.base.onPlace(this.baseState, p_56962_, p_56963_, p_56964_, false);
      }
   }

   public void onRemove(BlockState p_56908_, Level p_56909_, BlockPos p_56910_, BlockState p_56911_, boolean p_56912_) {
      if (!p_56908_.is(p_56911_.getBlock())) {
         this.baseState.onRemove(p_56909_, p_56910_, p_56911_, p_56912_);
      }
   }

   public void stepOn(Level p_154720_, BlockPos p_154721_, BlockState p_154722_, Entity p_154723_) {
      this.base.stepOn(p_154720_, p_154721_, p_154722_, p_154723_);
   }

   public boolean isRandomlyTicking(BlockState p_56947_) {
      return this.base.isRandomlyTicking(p_56947_);
   }

   public void randomTick(BlockState p_222523_, ServerLevel p_222524_, BlockPos p_222525_, RandomSource p_222526_) {
      this.base.randomTick(p_222523_, p_222524_, p_222525_, p_222526_);
   }

   public void tick(BlockState p_222513_, ServerLevel p_222514_, BlockPos p_222515_, RandomSource p_222516_) {
      this.base.tick(p_222513_, p_222514_, p_222515_, p_222516_);
   }

   public InteractionResult use(BlockState p_56901_, Level p_56902_, BlockPos p_56903_, Player p_56904_, InteractionHand p_56905_, BlockHitResult p_56906_) {
      return this.baseState.use(p_56902_, p_56904_, p_56905_, p_56906_);
   }

   public void wasExploded(Level p_56878_, BlockPos p_56879_, Explosion p_56880_) {
      this.base.wasExploded(p_56878_, p_56879_, p_56880_);
   }

   public BlockState getStateForPlacement(BlockPlaceContext p_56872_) {
      Direction direction = p_56872_.getClickedFace();
      BlockPos blockpos = p_56872_.getClickedPos();
      FluidState fluidstate = p_56872_.getLevel().getFluidState(blockpos);
      return this.defaultBlockState()
              .setValue(FACING, p_56872_.getHorizontalDirection())
              .setValue(HALFSIDE, direction == Direction.UP ? HalfSide.BOTTOM : (direction == Direction.DOWN ? HalfSide.TOP : HalfSide.SIDE))
              .setValue(WATERLOGGED, Boolean.valueOf(fluidstate.getType() == Fluids.WATER));
   }

   public BlockState updateShape(BlockState p_56925_, Direction p_56926_, BlockState p_56927_, LevelAccessor p_56928_, BlockPos p_56929_, BlockPos p_56930_) {
      if (p_56925_.getValue(WATERLOGGED)) {
         p_56928_.scheduleTick(p_56929_, Fluids.WATER, Fluids.WATER.getTickDelay(p_56928_));
      }

      return p_56926_.getAxis().isHorizontal() ? p_56925_ : super.updateShape(p_56925_, p_56926_, p_56927_, p_56928_, p_56929_, p_56930_);
   }

   private static boolean canTakeShape(BlockState p_56971_, BlockGetter p_56972_, BlockPos p_56973_, Direction p_56974_) {
      BlockState blockstate = p_56972_.getBlockState(p_56973_.relative(p_56974_));
      return !isStairs(blockstate) || blockstate.getValue(FACING) != p_56971_.getValue(FACING) || blockstate.getValue(HALFSIDE) != p_56971_.getValue(HALFSIDE);
   }

   public static boolean isStairs(BlockState p_56981_) {
      return p_56981_.getBlock() instanceof StairBlock;
   }

   public BlockState rotate(BlockState p_56922_, Rotation p_56923_) {
      return p_56922_.setValue(FACING, p_56923_.rotate(p_56922_.getValue(FACING)));
   }

   public BlockState mirror(BlockState p_56919_, Mirror p_56920_) {
      return super.mirror(p_56919_, p_56920_);
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> p_56932_) {
      p_56932_.add(FACING, HALFSIDE, WATERLOGGED);
   }

   public FluidState getFluidState(BlockState p_56969_) {
      return p_56969_.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(p_56969_);
   }

   public boolean isPathfindable(BlockState p_56891_, BlockGetter p_56892_, BlockPos p_56893_, PathComputationType p_56894_) {
      return false;
   }
}