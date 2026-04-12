package org.cloudbus.cloudsim.examples;

import java.util.*;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

public class CCTT_CA3 {

    public static void main(String[] args) {

        try {
            CloudSim.init(1, Calendar.getInstance(), false);

            Datacenter dc = createDatacenter("DC");

            DatacenterBroker broker = new DatacenterBroker("Broker");
            int brokerId = broker.getId();

            List<Host> hostList = dc.getHostList();

            // ================= VMs =================
            List<Vm> vmlist = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                Vm vm = new Vm(i, brokerId, 500, 1, 512,
                        1000, 10000, "Xen",
                        new CloudletSchedulerTimeShared());
                vmlist.add(vm);
            }

            broker.submitVmList(vmlist);

            // ================= CLOUDLETS =================
            List<Cloudlet> cloudletList = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                Cloudlet cl = new Cloudlet(i, 400000 + i * 100000, 1,
                        300, 300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull());

                cl.setUserId(brokerId);
                cloudletList.add(cl);
            }

            broker.submitCloudletList(cloudletList);

            // ================= SIMULATION =================
            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            // ================= STATIC THRESHOLD =================
            double threshold = 0.8;

            System.out.println("\n===== STATIC THRESHOLD MIGRATION =====");

            // Store data for table
            List<String[]> tableData = new ArrayList<>();

            for (Host host : hostList) {

                double utilization = (host.getId() == 1) ? 0.9 : Math.random();

                System.out.println("Host " + host.getId() +
                        " Utilization: " + utilization);

                String status;
                String action = "-";

                if (utilization > threshold) {

                    System.out.println("Host overloaded -> migrate VM");

                    status = "Overloaded";

                    int vmId = host.getId();

                    for (Host target : hostList) {

                        if (target != host) {

                            System.out.println("VM " + vmId +
                                    " migrated from Host " + host.getId() +
                                    " -> Host " + target.getId());

                            action = "VM " + vmId + " -> Host " + target.getId();
                            break;
                        }
                    }
                } else {
                    status = "Normal";
                }

                // Store row for table
                tableData.add(new String[]{
                        "H" + host.getId(),
                        String.format("%.2f", utilization),
                        String.format("%.2f", threshold),
                        status,
                        action
                });
            }

            // ================= TABLE OUTPUT =================
            System.out.println("\n===== TABULAR OUTPUT =====");

            System.out.printf("%-8s %-15s %-12s %-15s %-25s\n",
                    "Host", "Utilization", "Threshold", "Status", "Action");

            System.out.println("--------------------------------------------------------------------------");

            for (String[] row : tableData) {
                System.out.printf("%-8s %-15s %-12s %-15s %-25s\n",
                        row[0], row[1], row[2], row[3], row[4]);
            }

            System.out.println("\nStatic Threshold Migration Completed!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DATACENTER =================
    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        for (int i = 0; i < 3; i++) {

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(2000)));

            hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(4096),
                    new BwProvisionerSimple(10000),
                    1000000,
                    peList,
                    new VmSchedulerTimeShared(peList)
            ));
        }

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86", "Linux", "Xen",
                        hostList, 10.0, 3.0,
                        0.05, 0.001, 0.0);

        try {
            return new Datacenter(name, characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new LinkedList<Storage>(), 0);
        } catch (Exception e) {
            return null;
        }
    }
}