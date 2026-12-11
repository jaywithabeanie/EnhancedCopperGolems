# Sorting

Minecraft's behaviour is called `TransportItemsBetweenContainers`: go to a copper chest, take something, then visit
other containers until one takes it. `TransportItemsBetweenContainersMixin.java` changes it where the table says so.

|                                | Vanilla                         | Here                                                                |
| ------------------------------ | ------------------------------- | ------------------------------------------------------------------- |
| Sorts into                     | Chests and trapped chests       | Every container in our tag                                          |
| Looks at                       | Chests only                     | Every container, and the tag decides                                |
| Blocked by a block on top      | Everything                      | Only a chest. A shulker box when its lid can't open, a barrel never |
| Takes                          | One slot                        | More slots with the same item, until it carries enough              |
| Puts away                      | In the first slot with any room | Onto the same item first, then in a free slot                       |
| A shulker box in a shulker box | Allowed                         | Refused, like for a player                                          |

Whether a container is the right one for an item is still decided by Minecraft.

## Taking from several slots

Minecraft counts ticks at a container, and opens, plays sounds and closes at fixed ones. It takes the items and closes
at the last tick. To stay longer, the mixin does this:

1. At that last tick it takes the first slot itself, instead of Minecraft.
2. While there's more to take, it shows Minecraft the tick just before the last. So the container stays open and no
   sound plays twice.
3. When it's done it shows the last tick once, and Minecraft closes the container as usual.

The golem is a little slower per slot than a courier allay.

## Easy to break

- A golem that holds something only looks for places to put it. So `hasValidTarget` has to keep the copper chest as its
  target while it's still taking, or it walks off after the first slot.
- Every visit ends in `onStartTravelling`, also when the golem panics or is on a lead. That's the place to stop taking
  and to close things.
- A shulker box doesn't keep a list of who has it open, and Minecraft only closes what's on such a list. So
  `ShulkerBoxBlockEntityMixin.java` makes that list, and `onStartTravelling` closes the box. Otherwise it stays open
  forever.
- A golem that's pushed away while it's taking keeps what it has and brings that away.
