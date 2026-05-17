# Back in Blackout

Back in Blackout is a Java simulation of a satellite communication network orbiting Jupiter. The system models devices, satellites, file storage, file transfers, satellite movement, line-of-sight communication, relay routing, teleportation behaviour, and moving devices travelling across Jupiter's surface.

The simulation is controlled through `BlackoutController` and can also be visualised through the bundled frontend served by `App.java`.

## What the Software Does

The software maintains a live world state containing devices, satellites, files, slopes, active transfers, and entity positions. Each simulation step advances the world by one minute. During each minute, satellites and moving devices update their positions, communicable entities are recalculated, and active file transfers progress according to each satellite's bandwidth rules.

At any point, the user or frontend can:

- create and remove devices;
- create and remove satellites;
- add files to devices;
- send files between compatible entities;
- inspect the current state of any entity;
- list all devices and satellites;
- find which entities can currently communicate;
- run the simulation forward by one or more minutes;
- create slopes that affect moving devices.

## Simulation Model

The simulation is two-dimensional. Jupiter is represented as a circular body with a radius of `69,911 km`. Entity positions are represented using angular coordinates around Jupiter, with distances measured in kilometres.

The world advances in one-minute ticks:

```text
WorldState_00 -> WorldState_01 -> WorldState_02 -> ...
```

Each tick performs three main updates:

1. move satellites and moving devices;
2. update visibility and communication reachability;
3. progress or cancel active file transfers.

Satellites move according to constant linear velocity. Their angular movement depends on their current orbital height. Devices normally stay fixed on Jupiter's surface, except moving devices, which travel anticlockwise along the surface and may change height when crossing slopes.

## Entities

The simulation contains two broad entity types: devices and satellites.

### Devices

Devices sit on or move along the surface of Jupiter. They can store files and communicate with compatible satellites when visibility and range allow it.

Supported device types:

| Device Type | Range | Behaviour |
| --- | ---: | --- |
| `HandheldDevice` | `50,000 km` | Short-range portable device |
| `LaptopDevice` | `100,000 km` | Medium-range portable computer |
| `DesktopDevice` | `200,000 km` | Long-range fixed computer or server |

Devices can hold an unlimited number of files. Files can be created directly on devices and then uploaded to satellites.

### Moving Devices

Any device type can also be created as a moving device. Moving devices travel anticlockwise along Jupiter's surface.

| Moving Device Type | Speed |
| --- | ---: |
| `HandheldDevice` | `50 km/min` |
| `LaptopDevice` | `30 km/min` |
| `DesktopDevice` | `20 km/min` |

Moving devices follow the current surface height of Jupiter. If they pass over a slope, their height changes according to that slope. A moving device can never go below Jupiter's base radius.

### Satellites

Satellites orbit Jupiter and provide communication and file-transfer capability.

#### `StandardSatellite`

A basic communication satellite.

- Moves clockwise by default.
- Linear speed: `2,500 km/min`.
- Range: `150,000 km`.
- Supports communication with handheld devices, laptop devices, and other satellites.
- Does not support desktop devices.
- Stores up to `3` files or `80` bytes, whichever limit is reached first.
- Sends `1 byte/min` and receives `1 byte/min`.
- Can only send or receive one file at a time.

#### `TeleportingSatellite`

A satellite with special teleportation behaviour.

- Starts moving anticlockwise.
- Linear speed: `1,000 km/min`.
- Range: `200,000 km`.
- Supports all device types and other satellites.
- Stores up to `200` bytes.
- Sends `10 bytes/min` and receives `15 bytes/min`.
- When it reaches `180°`, it teleports to `0°` and reverses direction.

Teleportation affects transfers:

- If the satellite is sending a file to a device or another satellite, the remaining file data is delivered instantly, but all lowercase `t` characters are removed from the remaining content.
- If a device is uploading to the teleporting satellite, the transfer fails, the partial file is removed from the satellite, and all lowercase `t` characters are removed from the source file on the device.
- If a satellite-to-satellite transfer is in progress and either satellite teleports, the same instant-completion rule applies.

#### `RelaySatellite`

A routing satellite used to extend communication reach.

- Linear speed: `1,500 km/min`.
- Range: `300,000 km`.
- Supports all device types and other satellites.
- Cannot store files.
- Cannot be the direct source or destination of a file transfer.
- Has no bandwidth limit.
- Automatically enables communication between two compatible entities when direct range or visibility is not enough.

Relay satellites only move within the angular region from `140°` to `190°`. When a relay reaches either boundary, it reverses direction on the next simulation tick. If a relay starts outside this region, it chooses the shortest direction back into the relay region.

Relay satellites do not override compatibility rules. For example, a desktop device still cannot send a file to a `StandardSatellite`, even if a relay makes them geometrically reachable.

## Files and Transfers

Files are identified by filename and store string content. One character is treated as one byte. Devices can create files instantly, while satellites receive files through simulated transfers.

Files can be transferred:

- from a device to a satellite;
- from a satellite to a device;
- from one satellite to another satellite.

Files cannot be transferred directly from one device to another.

Transfers are not instant unless a teleporting satellite triggers special behaviour. In normal operation, transfer speed depends on the sending or receiving satellite's bandwidth. If multiple transfers use the same satellite bandwidth at the same time, bandwidth is shared fairly between them.

A recipient stores a partial file while a transfer is in progress. The file becomes complete once all bytes have been transferred.

If an entity goes out of range or loses visibility before the transfer completes, the partial file is removed from the recipient.

## Communication Rules

Two entities can communicate only when the communication is valid under all of these rules:

1. the target is within the source entity's communication range;
2. the entities have clear line-of-sight and the connection does not pass through Jupiter;
3. the source and target types are compatible;
4. any relay path still respects the underlying compatibility rules.

The method `communicableEntitiesInRange(String id)` returns the currently reachable and compatible entities for a given entity.

## Storage and Bandwidth Rules

Satellites enforce storage and bandwidth constraints.

A file transfer may fail if:

- the source does not have the file;
- the source file is still incomplete;
- the target already has the file;
- the relevant satellite has no available bandwidth;
- the receiving satellite does not have enough file capacity or byte storage.

The system uses specific file-transfer exceptions to report these cases:

| Condition | Exception |
| --- | --- |
| Source file missing or incomplete | `VirtualFileNotFoundException` |
| Target already has the file | `VirtualFileAlreadyExistsException` |
| Satellite bandwidth is full | `VirtualFileNoBandwidthException` |
| Satellite storage is full | `VirtualFileNoStorageSpaceException` |

## Slopes

Slopes change the surface height of Jupiter over a range of angles. A slope is defined by:

- a start angle;
- an end angle;
- a gradient.

When a moving device travels across a slope, its height changes according to the slope gradient. If a downward slope would place the device below Jupiter's base radius, the device remains at the base radius instead.

Where slopes overlap, the visible surface is determined by the relative gradients and directions of the overlapping slopes. The active surface is the one that forms the actual traversable height for moving devices at that angle.

## Controller API

The main simulation behaviour is exposed through `BlackoutController`.

### Entity Creation and Removal

```java
public void createDevice(String deviceId, String type, Angle position);
public void createDevice(String deviceId, String type, Angle position, boolean isMoving);
public void removeDevice(String deviceId);

public void createSatellite(String satelliteId, String type, double height, Angle position);
public void removeSatellite(String satelliteId);
```

### World Queries

```java
public List<String> listDeviceIds();
public List<String> listSatelliteIds();
public EntityInfoResponse getInfo(String id);
public List<String> communicableEntitiesInRange(String id);
```

### File Operations

```java
public void addFileToDevice(String deviceId, String filename, String content);
public void sendFile(String fileName, String fromId, String toId) throws FileTransferException;
```

### Simulation and Terrain

```java
public void simulate();
public void simulate(int numberOfMinutes);
public void createSlope(int startAngle, int endAngle, int gradient);
```

## Entity Information

`getInfo(String id)` returns an `EntityInfoResponse` containing:

- entity ID;
- angular position;
- height;
- entity type;
- all files currently stored on the entity.

Each file is represented by `FileInfoResponse`, which records:

- filename;
- current file content held by the entity;
- final file size;
- whether the file transfer is complete.

Partial files appear with incomplete content and are marked as not complete.

## Visual Interface

The bundled frontend provides an interactive view of the simulation. Through the UI, users can:

- inspect devices and satellites;
- view stored files;
- create files on devices;
- send files between entities;
- create or remove entities;
- preview possible communication targets;
- run the simulation forward.

The frontend communicates with the Java backend through the web server launched by `App.java`.

## Example Scenario

A typical simulation flow looks like this:

1. Create a `StandardSatellite` in orbit around Jupiter.
2. Create a `HandheldDevice` within range of the satellite.
3. Add a file to the handheld device.
4. Send the file from the handheld device to the satellite.
5. Advance the simulation until the transfer completes.
6. Move the simulation forward until the satellite comes within range of another device.
7. Send the completed file from the satellite down to that device.

Because transfers are bandwidth-limited, a file may take multiple simulation minutes to complete. The recipient will show a partial file until the transfer finishes.

## Design Overview

The system is designed around entities with shared behaviour and specialised subclasses for different device and satellite types. Common behaviour such as identity, position, height, file storage, movement, communication checks, and transfer handling is separated from type-specific rules such as bandwidth, range, supported devices, storage capacity, teleportation, relay routing, and moving-device speed.

This keeps the simulation extensible. New device types, satellite types, movement behaviours, storage rules, or transfer behaviours can be added without rewriting the whole controller.
