# Renewable Cobalt (Forge 1.20.1 / Tinkers' Construct addon)

The Gradle wrapper is set up at the project root (`gradlew`, `gradlew.bat`, and
`gradle/wrapper/`).

To build the mod, use JDK 17 and run `./gradlew build`.

Run this mod alongside Mantle and Tinker's Construct 1.20.1.

Many thanks to the one and only Xenon372 for making the budding cobalt crystal block and cobalt crystal block textures!

# Why are you doing this? Isn't cobalt already renewable?

The current ways to get cobalt are by mining and by finding (or bartering for) ancient tools which could have cobalt parts. Since gold is renewable and piglin bartering doesn't spend the piglins, cobalt is technically renewable. Though, the chances of getting an appreciable amount of cobalt are essentially nil.

# Why are you doing it like this? Why not just add cobalt to the piglin bartering loot table?

Piglin Bartering is still important to this mod's progression--the budding cobalt crystal block that generates the renewable cobalt is a rare drop in the Piglin bartering table, with a weight of 2. While you can get a few cobalt shards from bartering, I deliberately kept the numbers pretty small so that setting up a cobalt shard farm via the crystalline cobalt is the key to getting even more.

# Cobalt isn't even that rare. Why make this mod?

Cobalt isn't rare, and the nether has all you need -- in single-player. In multiplayer, everyone still needs around the same amount of cobalt for their endgame gear. Adding more endgame materials isn't enough, because the middlegame also depends on cobalt too. If someone joins a server late, it's possible that the explored and safe areas no longer have any cobalt.
This asserts itself with as few as four consistent players. In a server with 12, 20 or 100 players, it's very possible that there will simply be no cobalt within a reasonable distance, locking players out of finding and securing their own supply of an important material.

# What if those geodes and veins are too much cobalt? What if I don't want to make piglin farms critical to progression?

While I don't have a config file yet, I plan to have config toggles that can disable the cobalt geodes, the cobalt veins, or the cobalt shard drops from piglins. 
The good news is that the budding cobalt crystal block drops itself when mined with a pickaxe, though I may change this if just being able to mine and replace them proves too powerful.

# Why did you decide on making the budding cobalt crystals the way to renew it?

Tinker's Construct already has a cobalt crystal cluster worldgen feature that's placed inside geodes. I talked to the great minds on the Tinker's Construct discord and presented a list of ways I could make cobalt renewable, and the budding cobalt crystal idea was the one that received the best feedback.
